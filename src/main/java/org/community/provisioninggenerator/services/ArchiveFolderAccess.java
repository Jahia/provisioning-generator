package org.community.provisioninggenerator.services;

import org.jahia.api.Constants;
import org.jahia.api.content.JCRTemplate;
import org.jahia.osgi.BundleUtils;
import org.jahia.services.content.JCRNodeWrapper;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import java.util.Collections;

/**
 * Read access rules of the folder that holds the generated archive: server administrators and members of the
 * system site's privileged group, which holders of the provisioning-generator-administrator role join.
 */
@Component(immediate = true, service = {})
public class ArchiveFolderAccess {

    private static final Logger LOGGER = LoggerFactory.getLogger(ArchiveFolderAccess.class);
    public static final String ARCHIVE_FOLDER_PATH = "/sites/systemsite/files/provisioning-generator";
    static final String READER_PRINCIPAL = "g:site-privileged";
    static final String READER_ROLE = "privileged";

    /**
     * Applies the rules to {@code folder}. Returns {@code true} when its access rules changed.
     */
    public static boolean restrict(JCRNodeWrapper folder) throws RepositoryException {
        if (folder.getAclInheritanceBreak()) {
            return false;
        }
        folder.setAclInheritanceBreak(true);
        folder.grantRoles(READER_PRINCIPAL, Collections.singleton(READER_ROLE));
        return true;
    }

    @Activate
    protected void activate() {
        final JCRTemplate template = BundleUtils.getOsgiService(JCRTemplate.class, null);
        if (template == null) {
            return;
        }
        try {
            template.doExecuteWithSystemSessionAsUser(null, Constants.EDIT_WORKSPACE, null, session -> {
                if (session.nodeExists(ARCHIVE_FOLDER_PATH) && restrict(session.getNode(ARCHIVE_FOLDER_PATH))) {
                    session.save();
                }
                return null;
            });
        } catch (RepositoryException | RuntimeException e) {
            LOGGER.warn("Could not apply the access rules of {}: {}", ARCHIVE_FOLDER_PATH, e.toString());
        }
    }
}
