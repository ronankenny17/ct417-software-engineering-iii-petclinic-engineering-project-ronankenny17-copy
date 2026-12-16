/*
 * Copyright 2002-2013 the original author or authors.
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
package org.springframework.samples.petclinic.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

public class VisitLifecycleTests {

    @Test
    public void newVisitStartsScheduled() {
        assertEquals(VisitStatus.SCHEDULED, new Visit().getStatus());
    }

    @Test
    public void scheduledVisitCanBeCompleted() {
        Visit visit = new Visit();

        visit.changeStatus(VisitStatus.COMPLETED);

        assertEquals(VisitStatus.COMPLETED, visit.getStatus());
    }

    @Test
    public void scheduledVisitCanBeCancelled() {
        Visit visit = new Visit();

        visit.changeStatus(VisitStatus.CANCELLED);

        assertEquals(VisitStatus.CANCELLED, visit.getStatus());
    }

    @Test
    public void completedVisitCannotBeRescheduled() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.COMPLETED);

        assertRejectedTransition(visit, VisitStatus.SCHEDULED, VisitStatus.COMPLETED);
    }

    @Test
    public void cancelledVisitCannotBeCompleted() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.CANCELLED);

        assertRejectedTransition(visit, VisitStatus.COMPLETED, VisitStatus.CANCELLED);
    }

    @Test
    public void completedVisitCannotBeCancelled() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.COMPLETED);

        assertRejectedTransition(visit, VisitStatus.CANCELLED, VisitStatus.COMPLETED);
    }

    @Test
    public void cancelledVisitCannotBeRescheduled() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.CANCELLED);

        assertRejectedTransition(visit, VisitStatus.SCHEDULED, VisitStatus.CANCELLED);
    }

    @Test
    public void requestingCurrentStatusIsANoOp() {
        Visit visit = new Visit();
        visit.changeStatus(VisitStatus.COMPLETED);

        visit.changeStatus(VisitStatus.COMPLETED);

        assertEquals(VisitStatus.COMPLETED, visit.getStatus());
    }

    @Test
    public void nullStatusIsRejectedWithoutChangingCurrentStatus() {
        Visit visit = new Visit();

        try {
            visit.changeStatus(null);
            fail("Expected a null status to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals(VisitStatus.SCHEDULED, visit.getStatus());
        }
    }

    private void assertRejectedTransition(Visit visit, VisitStatus requestedStatus, VisitStatus expectedStatus) {
        try {
            visit.changeStatus(requestedStatus);
            fail("Expected a terminal visit to reject a status change");
        } catch (InvalidVisitStatusTransitionException expected) {
            assertEquals(expectedStatus, visit.getStatus());
        }
    }
}
