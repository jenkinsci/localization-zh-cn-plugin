package io.jenkins.plugins.localization_zh_cn;

import edu.umd.cs.findbugs.annotations.NonNull;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import hudson.Extension;
import hudson.model.User;
import hudson.model.UserProperty;
import hudson.model.UserPropertyDescriptor;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

/**
 * Kept so user records saved by older releases still load without an old data warning.
 * It is not added to users anymore and not shown anywhere.
 */
@Deprecated
@Restricted(NoExternalUse.class)
public class UserCommunityProperty extends UserProperty {

    @SuppressFBWarnings(value = "UUF_UNUSED_FIELD", justification = "Read from old user records")
    private String showCondition;

    @Extension
    public static final class DescriptorImpl extends UserPropertyDescriptor {

        @Override
        public UserProperty newInstance(User user) {
            return null;
        }

        @Override
        public boolean isEnabled() {
            return false;
        }

        @NonNull
        @Override
        public String getDisplayName() {
            return "Chinese Community (removed)";
        }
    }
}
