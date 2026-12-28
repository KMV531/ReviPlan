package com.example.reviplan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class RevisionTest {

    private final Revision revision = new Revision(
            1, "TCP/IP", "Réseaux", "2026-12-20", 45, Collections.emptyList());

    @Test
    public void dateCourte() {
        assertEquals("20/12/2026", revision.getDateCourte());
    }

    @Test
    public void dateLongue() {
        assertEquals("20 déc. 2026", revision.getDateLongue());
    }

    @Test
    public void notes_unPointParLigneNonVide() {
        assertEquals(Arrays.asList("JUnit 5, assertions", "Mocks"),
                Revision.notesEnPoints("  JUnit 5, assertions \r\n\n   \nMocks\n"));
    }

    @Test
    public void notes_vides() {
        assertTrue(Revision.notesEnPoints("  \n ").isEmpty());
    }
}
