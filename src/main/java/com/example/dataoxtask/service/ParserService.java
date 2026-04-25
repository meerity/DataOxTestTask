package com.example.dataoxtask.service;

import com.example.dataoxtask.dto.GetroJob;
import com.example.dataoxtask.model.Vacancy;
import com.example.dataoxtask.repository.VacancyRepository;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParserService {

    private final VacancyRepository vacancyRepository;
    private final GoogleSheetsService googleSheetsService;
    private final OkHttpClient httpClient = new OkHttpClient();

    @Value("${parser.getro.url}")
    private String apiUrl;

    private final ExecutorService executor = Executors.newFixedThreadPool(10);

    @Scheduled(fixedDelay = 3600000)
    public void syncVacancies() {
        log.info("Start syncing vacancies...");
        LocalDateTime startTime = LocalDateTime.now();
        long startMillis = System.currentTimeMillis();

        try {
            String jsonPayload = "{\"hitsPerPage\": 100, \"page\": 0, \"filters\": {\"q\": \"\"}, \"query\": \"\"}";
            RequestBody body = RequestBody.create(jsonPayload, MediaType.parse("application/json; charset=utf-8"));

            Request request = new Request.Builder()
                    .url(apiUrl)
                    .post(body)
                    .header("Accept", "application/json")
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36")
                    .header("Origin", "https://jobs.techstars.com")
                    .header("Referer", "https://jobs.techstars.com/jobs")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.error("API error: {}", response.code());
                    return;
                }

                String responseBody = response.body().string();
                List<GetroJob> jobs = parseJsonToJobs(responseBody);

                processJobsMultithreaded(jobs);

                log.info("Parsing completed! Got {} vacancies in {} ms",
                        jobs.size(), (System.currentTimeMillis() - startMillis));

                googleSheetsService.logParsingStats(startTime, LocalDateTime.now(), jobs.size());
            }
        } catch (Exception e) {
            log.error("Critical exception on parsing", e);
        }
    }

    private List<GetroJob> parseJsonToJobs(String json) {
        List<GetroJob> jobsList = new ArrayList<>();
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        if (root.has("results") && !root.get("results").isJsonNull()) {
            JsonObject resultsObj = root.getAsJsonObject("results");

            if (resultsObj.has("jobs") && !resultsObj.get("jobs").isJsonNull()) {
                JsonArray jobsArray = resultsObj.getAsJsonArray("jobs");

                for (JsonElement elem : jobsArray) {
                    JsonObject jobObj = elem.getAsJsonObject();
                    GetroJob job = new GetroJob();

                    job.setId(jobObj.has("id") && !jobObj.get("id").isJsonNull() ? jobObj.get("id").getAsLong() : null);
                    job.setTitle(jobObj.has("title") && !jobObj.get("title").isJsonNull() ? jobObj.get("title").getAsString() : null);
                    job.setUrl(jobObj.has("url") && !jobObj.get("url").isJsonNull() ? jobObj.get("url").getAsString() : null);

                    if (jobObj.has("organization") && !jobObj.get("organization").isJsonNull()) {
                        JsonObject org = jobObj.getAsJsonObject("organization");
                        job.setOrganizationName(org.has("name") && !org.get("name").isJsonNull() ? org.get("name").getAsString() : null);
                    }

                    if (jobObj.has("locations") && !jobObj.get("locations").isJsonNull()) {
                        List<String> locs = new ArrayList<>();
                        jobObj.getAsJsonArray("locations").forEach(l -> locs.add(l.getAsString()));
                        job.setLocations(locs);
                    }

                    if (jobObj.has("skills") && !jobObj.get("skills").isJsonNull()) {
                        List<String> skills = new ArrayList<>();
                        jobObj.getAsJsonArray("skills").forEach(s -> skills.add(s.getAsString()));
                        job.setSkills(skills);
                    }

                    jobsList.add(job);
                }
            }
        }
        return jobsList;
    }

    private void processJobsMultithreaded(List<GetroJob> jobs) {
        List<CompletableFuture<String>> futures = jobs.stream()
                .filter(job -> job.getId() != null)
                .map(job -> CompletableFuture.supplyAsync(() -> processSingleJob(job), executor))
                .toList();

        List<String> activeExternalIds = futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (!activeExternalIds.isEmpty()) {
            vacancyRepository.deactivateMissingVacancies(activeExternalIds);
        }
    }

    @Transactional
    protected String processSingleJob(GetroJob job) {
        String externalId = String.valueOf(job.getId());

        Vacancy vacancy = vacancyRepository.findByExternalId(externalId)
                .orElse(new Vacancy());

        vacancy.setExternalId(externalId);
        vacancy.setTitle(job.getTitle());
        vacancy.setJobLink(job.getUrl());
        vacancy.setCompanyName(job.getOrganizationName());

        if (job.getLocations() != null && !job.getLocations().isEmpty()) {
            vacancy.setLocation(job.getLocations().get(0));
        }

        if (job.getSkills() != null) {
            vacancy.setTags(new HashSet<>(job.getSkills()));
        }

        vacancy.setActive(true);
        vacancyRepository.save(vacancy);

        return externalId;
    }
}