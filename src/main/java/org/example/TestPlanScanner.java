package org.example;


import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TestPlanScanner {
    public static List<TestStep> buildPlan(Class<?> clazz) {

        List<TestStep> tests = new ArrayList<>();
        for (Method method : clazz.getDeclaredMethods()){
            if (method.isAnnotationPresent(TestId.class)){
                TestId testId = method.getAnnotation(TestId.class);
                TestStep testStep = new TestStep(testId.value(), method.getName(), testId.order());
                tests.add(testStep);
            }
        }

        // Предполагается, что значения order уникальные
        tests.sort(Comparator.comparingInt(TestStep::order));

        return tests;
    }

    public static void main(String[] args){
        List<TestStep> testSteps = buildPlan(Checklist.class);

        if (testSteps.isEmpty()){
            System.out.println("Кейсов нет");
            return;
        }

        System.out.println("План прогона для Checklist:");
        for (TestStep step : testSteps){
            System.out.printf("\t%d. %s → %s\n", step.order(), step.id(), step.methodName());
        }
    }
}