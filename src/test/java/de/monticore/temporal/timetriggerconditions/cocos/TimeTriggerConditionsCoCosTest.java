/* (c) https://github.com/MontiCore/monticore */
package de.monticore.temporal.timetriggerconditions.cocos;

import de.se_rwth.commons.logging.Log;
import org.junit.jupiter.api.Test;
import de.monticore.timetriggeredstatecharts.TimeTriggeredStatechartsMill;
import de.monticore.timetriggeredstatecharts.lang.AbstractTest;
import de.monticore.timetriggeredstatecharts._cocos.TimeTriggeredStatechartsCoCoChecker;
import de.monticore.timetriggeredstatecharts._parser.TimeTriggeredStatechartsParser;
import de.monticore.temporal.timetriggerconditions._cocos.AfterConditionHasValidDuration;
import de.monticore.temporal.timetriggerconditions._cocos.AfterConditionHasValidPeriod;
import de.monticore.temporal.timetriggerconditions._cocos.CronScheduleIsValid;
import de.monticore.temporal.timetriggerconditions._cocos.EveryTimeConditionHasValidRepetitions;
import de.monticore.temporal.timetriggerconditions._cocos.OnConditionHasValidValue;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TimeTriggerConditionsCoCosTest extends AbstractTest {
  
  @Test
  public void testConfiguredCheckerRunsAllConditionCoCos() throws IOException {
    TimeTriggeredStatechartsParser parser = TimeTriggeredStatechartsMill.parser();
    var result = parser.parse_StringSCArtifact("""
        statechart InvalidTimerConditions {
          initial state A;
          state B;
        
          A -> B after 10m;
          A -> B after PT0S;
          A -> B on 2025-02-29T12:00:00Z;
          A -> B every 10s 0 times;
          A -> B cron [*/0 * * * *];
        }
        """);
    
    assertFalse(parser.hasErrors());
    assertTrue(result.isPresent());
    Log.getFindings().clear();
    
    TimeTriggeredStatechartsCoCoChecker checker = new TimeTriggeredStatechartsCoCoChecker();
    checker.addCoCo(new AfterConditionHasValidDuration());
    checker.addCoCo(new AfterConditionHasValidPeriod());
    checker.addCoCo(new OnConditionHasValidValue());
    checker.addCoCo(new EveryTimeConditionHasValidRepetitions());
    checker.addCoCo(new CronScheduleIsValid());
    checker.checkAll(result.get());
    
    assertHasFinding(AfterConditionHasValidDuration.UNSUPPORTED_UNIT);
    assertHasFinding(AfterConditionHasValidPeriod.NON_POSITIVE_PERIOD);
    assertHasFinding(OnConditionHasValidValue.INVALID_DATE_TIME);
    assertHasFinding(EveryTimeConditionHasValidRepetitions.NON_POSITIVE_REPETITIONS);
    assertHasFinding(CronScheduleIsValid.INVALID_STEP);
  }
  
  protected void assertHasFinding(String errorCode) {
    assertTrue(Log.getFindings().stream().anyMatch(finding -> finding.getMsg().contains(errorCode)),
        errorCode);
  }
  
}
