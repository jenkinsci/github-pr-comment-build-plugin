package com.adobe.jenkins.github_pr_comment_build;

import com.cloudbees.jenkins.GitHubRepositoryName;
import hudson.Extension;
import net.sf.json.JSONObject;
import org.kohsuke.github.GHEvent;

import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.google.common.collect.Sets.immutableEnumSet;
import static org.kohsuke.github.GHEvent.PULL_REQUEST;

/**
 * This subscriber manages {@link GHEvent} PULL_REQUEST events with the ready_for_review action. When a draft pull
 * request is marked as ready for review, its head commit does not change, so the branch source does not start a
 * build. A pipeline that skips its tests on a draft can use this trigger to run them once the draft is ready.
 */
@Extension
public class PRReadyForReviewGHEventSubscriber
        extends BasePRGHEventSubscriber<TriggerPRReadyForReviewBranchProperty, Void> {
    /**
     * Logger.
     */
    private static final Logger LOGGER = Logger.getLogger(PRReadyForReviewGHEventSubscriber.class.getName());
    /**
     * String representing the ready for review action on a pull request.
     */
    private static final String ACTION_READY_FOR_REVIEW = "ready_for_review";

    @Override
    protected Set<GHEvent> events() {
        return immutableEnumSet(PULL_REQUEST);
    }

    @Override
    protected Class<TriggerPRReadyForReviewBranchProperty> getTriggerClass() {
        return TriggerPRReadyForReviewBranchProperty.class;
    }

    /**
     * Handles draft pull requests that are marked as ready for review.
     * @param event only PULL_REQUEST events
     * @param payload payload of gh-event. Never blank
     */
    @Override
    protected void onEvent(GHEvent event, String payload) {
        JSONObject json = JSONObject.fromObject(payload);

        JSONObject pullRequest = json.getJSONObject("pull_request");
        final String pullRequestUrl = pullRequest.getString("html_url");
        int pullRequestId = pullRequest.getInt("number");

        String action = json.getString("action");
        if (!ACTION_READY_FOR_REVIEW.equals(action)) {
            LOGGER.log(Level.FINER, "Pull request action is not ready_for_review ({0}) for PR {1}, ignoring",
                    new Object[] { action, pullRequestUrl }
            );
            return;
        }

        String author = json.getJSONObject("sender").getString("login");
        LOGGER.fine(() -> String.format("PR Ready For Review Author: %s", author));

        String repoUrl = getRepoUrl(json);
        final GitHubRepositoryName changedRepository = getChangedRepository(repoUrl);
        if (changedRepository == null) {
            return;
        }

        LOGGER.log(Level.FINE, "Received ready for review on PR {0} for {1}", new Object[] { pullRequestId, repoUrl });
        checkAndRunJobs(changedRepository, pullRequestId, author, null,
                (job, branchProp) -> new GitHubPullRequestReadyForReviewCause(author, pullRequestUrl));
    }
}
