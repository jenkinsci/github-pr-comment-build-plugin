package com.adobe.jenkins.github_pr_comment_build;

import hudson.model.Cause;
import org.jenkinsci.plugins.scriptsecurity.sandbox.whitelists.Whitelisted;
import org.kohsuke.stapler.export.Exported;

import java.io.Serializable;

/**
 * Cause of a build started when a draft pull request is marked as ready for review.
 */
public final class GitHubPullRequestReadyForReviewCause extends Cause implements Serializable {
    private final String readyForReviewAuthor;
    private final String pullRequestUrl;

    /**
     * Constructor.
     * @param readyForReviewAuthor the user who marked the pull request as ready for review
     * @param pullRequestUrl the URL for the GitHub pull request
     */
    public GitHubPullRequestReadyForReviewCause(String readyForReviewAuthor, String pullRequestUrl) {
        this.readyForReviewAuthor = readyForReviewAuthor;
        this.pullRequestUrl = pullRequestUrl;
    }

    @Whitelisted
    @Override
    public String getShortDescription() {
        return String.format("GitHub pull request marked as ready for review by %s", readyForReviewAuthor);
    }

    /**
     * Retrieves the user who marked the pull request as ready for review.
     * @return the user who marked the pull request as ready for review
     */
    @Whitelisted
    @Exported(visibility = 3)
    public String getReadyForReviewAuthor() {
        return readyForReviewAuthor;
    }

    /**
     * Retrieves the URL for the GitHub pull request for this cause.
     * @return the URL for the GitHub pull request
     */
    @Whitelisted
    @Exported(visibility = 3)
    public String getPullRequestUrl() {
        return pullRequestUrl;
    }
}
