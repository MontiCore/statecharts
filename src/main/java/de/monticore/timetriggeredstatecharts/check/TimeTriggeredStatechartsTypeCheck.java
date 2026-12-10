/* (c) https://github.com/MontiCore/monticore */
package de.monticore.timetriggeredstatecharts.check;

import de.monticore.siunit.siunitliterals.types3.SIUnitLiteralsTypeVisitor;
import de.monticore.timetriggeredstatecharts.TimeTriggeredStatechartsMill;
import de.monticore.triggeredstatecharts._visitor.TriggeredStatechartsTraverser;
import de.monticore.triggeredstatecharts.check.TriggeredStatechartsTypeCheck;
import de.monticore.types3.Type4Ast;
import de.monticore.types3.generics.context.InferenceContext4Ast;

/** Extends the host type-check setup with the shared SI literal type visitor. */
public class TimeTriggeredStatechartsTypeCheck extends TriggeredStatechartsTypeCheck {

  protected TimeTriggeredStatechartsTypeCheck(TriggeredStatechartsTraverser traverser,
      Type4Ast type4Ast, InferenceContext4Ast context) {
    super(traverser, type4Ast, context);
  }

  public static void init() {
    var traverser = TimeTriggeredStatechartsMill.inheritanceTraverser();
    Type4Ast type4Ast = new Type4Ast();
    initTC3Delegate(traverser, type4Ast, new InferenceContext4Ast());
    SIUnitLiteralsTypeVisitor visitor = new SIUnitLiteralsTypeVisitor();
    visitor.setType4Ast(type4Ast);
    traverser.add4SIUnitLiterals(visitor);
  }
}
