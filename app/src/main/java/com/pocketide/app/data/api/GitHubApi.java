package com.pocketide.app.data.api;

import com.pocketide.app.data.model.GitHubModels.*;
import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface GitHubApi {
    @GET("user")
    Call<User> getMe();

    @GET("user/repos?sort=updated&per_page=100")
    Call<List<Repo>> getMyRepos();

    @POST("user/repos")
    Call<Repo> createRepo(@Body CreateRepoRequest req);

    @GET("repos/{owner}/{repo}/contents/{path}")
    Call<List<RepoContent>> getDirContents(
            @Path("owner") String owner, @Path("repo") String repo,
            @Path(value = "path", encoded = true) String path, @Query("ref") String ref);

    @GET("repos/{owner}/{repo}/contents/{path}")
    Call<RepoContent> getFileContent(
            @Path("owner") String owner, @Path("repo") String repo,
            @Path(value = "path", encoded = true) String path, @Query("ref") String ref);

    @PUT("repos/{owner}/{repo}/contents/{path}")
    Call<ResponseBody> updateFile(
            @Path("owner") String owner, @Path("repo") String repo,
            @Path(value = "path", encoded = true) String path, @Body FileUpdateRequest req);

    @GET("repos/{owner}/{repo}/branches")
    Call<List<Branch>> getBranches(@Path("owner") String owner, @Path("repo") String repo);

    @GET("repos/{owner}/{repo}/actions/workflows")
    Call<WorkflowListResponse> getWorkflows(@Path("owner") String owner, @Path("repo") String repo);

    @POST("repos/{owner}/{repo}/actions/workflows/{workflow_id}/dispatches")
    Call<ResponseBody> dispatchWorkflow(
            @Path("owner") String owner, @Path("repo") String repo,
            @Path("workflow_id") long workflowId, @Body DispatchRequest req);

    @GET("repos/{owner}/{repo}/actions/runs?per_page=30")
    Call<WorkflowRunsResponse> getWorkflowRuns(@Path("owner") String owner, @Path("repo") String repo);

    @GET("repos/{owner}/{repo}/actions/runs/{run_id}/jobs")
    Call<JobsResponse> getRunJobs(@Path("owner") String owner, @Path("repo") String repo, @Path("run_id") long runId);

    @POST("repos/{owner}/{repo}/actions/runs/{run_id}/cancel")
    Call<ResponseBody> cancelRun(@Path("owner") String owner, @Path("repo") String repo, @Path("run_id") long runId);

    @POST("repos/{owner}/{repo}/actions/runs/{run_id}/rerun-failed-jobs")
    Call<ResponseBody> rerunFailed(@Path("owner") String owner, @Path("repo") String repo, @Path("run_id") long runId);

    @GET("repos/{owner}/{repo}/actions/runs/{run_id}/logs")
    @Streaming
    Call<ResponseBody> downloadRunLogs(@Path("owner") String owner, @Path("repo") String repo, @Path("run_id") long runId);

    @GET("repos/{owner}/{repo}/actions/runs/{run_id}/artifacts")
    Call<ArtifactsResponse> getRunArtifacts(@Path("owner") String owner, @Path("repo") String repo, @Path("run_id") long runId);

    @GET("repos/{owner}/{repo}/issues?per_page=50")
    Call<List<Issue>> getIssues(@Path("owner") String owner, @Path("repo") String repo, @Query("state") String state);

    @POST("repos/{owner}/{repo}/issues")
    Call<Issue> createIssue(@Path("owner") String owner, @Path("repo") String repo, @Body CreateIssueRequest req);

    @GET("repos/{owner}/{repo}/pulls?per_page=50")
    Call<List<PullRequest>> getPulls(@Path("owner") String owner, @Path("repo") String repo, @Query("state") String state);

    @GET("repos/{owner}/{repo}/pulls/{pull_number}/files")
    Call<List<PrFile>> getPrFiles(@Path("owner") String owner, @Path("repo") String repo, @Path("pull_number") int number);

    @PUT("repos/{owner}/{repo}/pulls/{pull_number}/merge")
    Call<ResponseBody> mergePr(@Path("owner") String owner, @Path("repo") String repo, @Path("pull_number") int number);
}
