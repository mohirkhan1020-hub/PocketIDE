package com.pocketide.app.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

public class GitHubModels {

    public static class User {
        public String login;
        public String name;
        @SerializedName("avatar_url") public String avatarUrl;
        @SerializedName("public_repos") public int publicRepos;
        public int followers;
        public int following;
        @SerializedName("created_at") public String createdAt;
    }

    public static class Repo {
        public long id;
        public String name;
        @SerializedName("full_name") public String fullName;
        public String description;
        @SerializedName("private") public boolean isPrivate;
        public String language;
        @SerializedName("stargazers_count") public int stars;
        @SerializedName("forks_count") public int forks;
        @SerializedName("watchers_count") public int watchers;
        @SerializedName("default_branch") public String defaultBranch;
        @SerializedName("updated_at") public String updatedAt;
        public User owner;
    }

    public static class RepoContent {
        public String name;
        public String path;
        public String sha;
        public long size;
        public String type; // "file" or "dir"
        public String content;
        public String encoding;
        @SerializedName("download_url") public String downloadUrl;
    }

    public static class Branch {
        public String name;
    }

    public static class WorkflowListResponse {
        public List<Workflow> workflows;
    }

    public static class Workflow {
        public long id;
        public String name;
        public String path;
        public String state;
    }

    public static class WorkflowRunsResponse {
        @SerializedName("workflow_runs") public List<WorkflowRun> workflowRuns;
    }

    public static class WorkflowRun {
        public long id;
        public String name;
        @SerializedName("run_number") public int runNumber;
        @SerializedName("head_branch") public String headBranch;
        @SerializedName("head_sha") public String headSha;
        public String status;     // queued, in_progress, completed
        public String conclusion; // success, failure, cancelled
        @SerializedName("created_at") public String createdAt;
        @SerializedName("updated_at") public String updatedAt;
        @SerializedName("display_title") public String displayTitle;
    }

    public static class JobsResponse {
        public List<Job> jobs;
    }

    public static class Job {
        public long id;
        public String name;
        public String status;
        public String conclusion;
        public List<JobStep> steps;
    }

    public static class JobStep {
        public String name;
        public String status;
        public String conclusion;
        public int number;
    }

    public static class ArtifactsResponse {
        public List<Artifact> artifacts;
    }

    public static class Artifact {
        public long id;
        public String name;
        @SerializedName("size_in_bytes") public long sizeInBytes;
        @SerializedName("archive_download_url") public String downloadUrl;
        @SerializedName("created_at") public String createdAt;
    }

    public static class Issue {
        public long id;
        public int number;
        public String title;
        public String body;
        public String state;
        public int comments;
        @SerializedName("created_at") public String createdAt;
        public User user;
        public List<Label> labels;
    }

    public static class Label {
        public String name;
        public String color;
    }

    public static class PullRequest {
        public long id;
        public int number;
        public String title;
        public String body;
        public String state;
        public boolean mergeable;
        public User user;
        public PrRef head;
        public PrRef base;
        @SerializedName("created_at") public String createdAt;
    }

    public static class PrRef {
        public String ref;
        public String sha;
    }

    public static class PrFile {
        public String filename;
        public int additions;
        public int deletions;
        public String patch;
    }

    public static class CreateRepoRequest {
        public String name;
        public String description;
        @SerializedName("private") public boolean isPrivate;
        @SerializedName("auto_init") public boolean autoInit;
        public CreateRepoRequest(String name, String description, boolean isPrivate, boolean autoInit) {
            this.name = name; this.description = description; this.isPrivate = isPrivate; this.autoInit = autoInit;
        }
    }

    public static class FileUpdateRequest {
        public String message;
        public String content; // Base64
        public String sha;
        public String branch;
        public FileUpdateRequest(String message, String content, String sha, String branch) {
            this.message = message; this.content = content; this.sha = sha; this.branch = branch;
        }
    }

    public static class DispatchRequest {
        public String ref;
        public Map<String, String> inputs;
        public DispatchRequest(String ref, Map<String, String> inputs) {
            this.ref = ref; this.inputs = inputs;
        }
    }

    public static class CreateIssueRequest {
        public String title;
        public String body;
        public List<String> labels;
        public CreateIssueRequest(String title, String body, List<String> labels) {
            this.title = title; this.body = body; this.labels = labels;
        }
    }
}
