package com.adobe.jenkins.github_pr_comment_build;

import hudson.Extension;
import org.kohsuke.stapler.DataBoundConstructor;

/**
 * Allows a draft GitHub pull request that is marked as ready for review to trigger an immediate build.
 */
public class TriggerPRReadyForReviewBranchProperty extends TriggerBranchProperty {

    /**
     * Constructor.
     */
    @DataBoundConstructor
    public TriggerPRReadyForReviewBranchProperty() {}

    @Extension
    public static class DescriptorImpl extends TriggerBranchPropertyDescriptorImpl {

        @Override
        public String getDisplayName() {
            return Messages.TriggerPRReadyForReviewBranchProperty_trigger_on_pull_request_ready_for_review();
        }
    }
}
