package org.community.provisioninggenerator.services;

import org.jahia.services.content.JCRNodeWrapper;
import org.junit.Test;

import javax.jcr.RepositoryException;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for the read access rules of the archive folder.
 */
public class ArchiveFolderAccessTest {

    @Test
    public void archiveFolderIsReadableByServerAdministrationRolesOnly() throws RepositoryException {
        final JCRNodeWrapper folder = mock(JCRNodeWrapper.class);
        when(folder.getAclInheritanceBreak()).thenReturn(false);

        assertThat(ArchiveFolderAccess.restrict(folder)).isTrue();

        verify(folder).setAclInheritanceBreak(true);
        verify(folder).grantRoles("g:site-privileged", Collections.singleton("privileged"));
    }

    @Test
    public void archiveFolderRulesAreAppliedOnce() throws RepositoryException {
        final JCRNodeWrapper folder = mock(JCRNodeWrapper.class);
        when(folder.getAclInheritanceBreak()).thenReturn(true);

        assertThat(ArchiveFolderAccess.restrict(folder)).isFalse();

        verify(folder, never()).setAclInheritanceBreak(anyBoolean());
        verify(folder, never()).grantRoles(anyString(), anySet());
    }
}
