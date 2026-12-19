package io.jenkins.plugins.localization_zh_cn;

import hudson.model.User;
import hudson.model.UserProperty;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

@WithJenkins
class UserCommunityPropertyTest {

    // Releases up to 390 saved this property for every user.
    private static final String OLD_RECORD = "<io.jenkins.plugins.localization__zh__cn.UserCommunityProperty plugin=\"localization-zh-cn@390.v5108421663e8\">"
            + "<showCondition>Chinese</showCondition>"
            + "</io.jenkins.plugins.localization__zh__cn.UserCommunityProperty>";

    @Test
    void oldRecordsStillLoad(JenkinsRule j) {
        assertInstanceOf(UserCommunityProperty.class, User.XSTREAM.fromXML(OLD_RECORD));
    }

    @Test
    void notAddedToUsers(JenkinsRule j) {
        User user = User.getById("alice", true);
        assertNull(user.getProperty(UserCommunityProperty.class));
        UserProperty.all().stream()
                .filter(d -> d instanceof UserCommunityProperty.DescriptorImpl)
                .forEach(d -> assertFalse(d.isEnabled()));
    }
}
