/*
 * Copyright 2002-2017 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Test;
import org.springframework.samples.petclinic.model.InvalidVisitStatusTransitionException;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.model.VisitStatus;
import org.springframework.samples.petclinic.repository.VisitRepository;

public class VisitServiceTests {

    @Test
    public void changingStatusFindsAndSavesVisit() {
        VisitRepository visitRepository = mock(VisitRepository.class);
        VisitService visitService = new VisitServiceImpl(visitRepository);
        Visit visit = new Visit();
        when(visitRepository.findById(1)).thenReturn(visit);

        Visit updatedVisit = visitService.changeVisitStatus(1, VisitStatus.COMPLETED);

        assertSame(visit, updatedVisit);
        assertEquals(VisitStatus.COMPLETED, updatedVisit.getStatus());
        verify(visitRepository).save(visit);
    }

    @Test
    public void requestingCurrentStatusDoesNotSaveVisit() {
        VisitRepository visitRepository = mock(VisitRepository.class);
        VisitService visitService = new VisitServiceImpl(visitRepository);
        Visit visit = new Visit();
        when(visitRepository.findById(1)).thenReturn(visit);

        assertSame(visit, visitService.changeVisitStatus(1, VisitStatus.SCHEDULED));

        verify(visitRepository, never()).save(visit);
    }

    @Test
    public void missingVisitIsNotSaved() {
        VisitRepository visitRepository = mock(VisitRepository.class);
        VisitService visitService = new VisitServiceImpl(visitRepository);

        assertNull(visitService.changeVisitStatus(404, VisitStatus.COMPLETED));

        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    public void rejectedTransitionIsNotSaved() {
        VisitRepository visitRepository = mock(VisitRepository.class);
        VisitService visitService = new VisitServiceImpl(visitRepository);
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.COMPLETED);
        when(visitRepository.findById(1)).thenReturn(visit);

        try {
            visitService.changeVisitStatus(1, VisitStatus.CANCELLED);
            fail("Expected the terminal status transition to be rejected");
        } catch (InvalidVisitStatusTransitionException expected) {
            assertEquals(VisitStatus.COMPLETED, visit.getStatus());
        }

        verify(visitRepository, never()).save(visit);
    }
}
