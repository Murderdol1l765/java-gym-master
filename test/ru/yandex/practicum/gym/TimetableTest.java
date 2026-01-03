package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

public class TimetableTest {

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник вернулось одно занятие
        TreeMap<TimeOfDay, List<TrainingSession>> monday = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, monday.get(new TimeOfDay(13, 0)).size());
        //Проверить, что за вторник не вернулось занятий
        TreeMap<TimeOfDay, List<TrainingSession>> tuesday = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        Assertions.assertEquals(0, tuesday.size());
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        // Проверить, что за понедельник вернулось одно занятие
        TreeMap<TimeOfDay, List<TrainingSession>> monday = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, monday.get(new TimeOfDay(13, 0)).size());
        // Проверить, что за четверг вернулось два занятия в правильном порядке: сначала в 13:00, потом в 20:00
        TreeMap<TimeOfDay, List<TrainingSession>> thursday = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        NavigableSet<TimeOfDay> keys = thursday.navigableKeySet();
        Assertions.assertEquals(new TimeOfDay(13, 0), keys.getFirst());
        Assertions.assertEquals(new TimeOfDay(20, 0), keys.getLast());
        // Проверить, что за вторник не вернулось занятий
        TreeMap<TimeOfDay, List<TrainingSession>> tuesday = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        Assertions.assertEquals(0, tuesday.size());
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник в 13:00 вернулось одно занятие
        List<TrainingSession> mondayInTime = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        Assertions.assertEquals(1, mondayInTime.size());
        //Проверить, что за понедельник в 14:00 не вернулось занятий
        List<TrainingSession> mondayOutTime = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(14, 0));
        Assertions.assertEquals(0, mondayOutTime.size());
    }

    @Test
    void testGetTrainingSessionsForDayAndTimeCollision() {
        Timetable timetable = new Timetable();
        Coach coach1 = new Coach("Васильев", "Николай", "Сергеевич");
        Coach coach2 = new Coach("Иванов", "Иван", "Иванович");
        Group group1 = new Group("Акробатика", Age.CHILD, 60);
        Group group2 = new Group("Растяжка", Age.ADULT, 60);

        TimeOfDay sameTime = new TimeOfDay(15, 0);

        // Добавляем две разные тренировки на одно и то же время
        timetable.addNewTrainingSession(new TrainingSession(group1, coach1, DayOfWeek.FRIDAY, sameTime));
        timetable.addNewTrainingSession(new TrainingSession(group2, coach2, DayOfWeek.FRIDAY, sameTime));

//         Проверяем, что в списке по этому времени лежат оба занятия
        List<TrainingSession> sessions = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.FRIDAY, sameTime);
        Assertions.assertEquals(2, sessions.size());
        Assertions.assertEquals("Васильев", sessions.getFirst().getCoach().getSurname());
        Assertions.assertEquals("Иванов", sessions.getLast().getCoach().getSurname());
    }

    @Test
    void testAddDuplicateTrainingSession() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        Group group = new Group("Йога", Age.ADULT, 60);
        TrainingSession session = new TrainingSession(group, coach, DayOfWeek.WEDNESDAY, new TimeOfDay(18, 0));

        // Добавляем одну и ту же тренировку дважды
        timetable.addNewTrainingSession(session);
        timetable.addNewTrainingSession(session);

        List<TrainingSession> sessions = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.WEDNESDAY, new TimeOfDay(18, 0));

        // проверка на то что структура данных позволяет хранить дубликаты
        Assertions.assertEquals(2, sessions.size());
    }

    @Test
    void testGetTrainingSessionsForEmptyTimetable() {
        Timetable timetable = new Timetable();

        // Проверяем, что методы не возвращают null и не падают на пустых данных
        TreeMap<TimeOfDay, List<TrainingSession>> emptyTimetable = timetable.getTrainingSessionsForDay(DayOfWeek.SUNDAY);
        List<TrainingSession> emptyTimetable2 = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.SUNDAY, new TimeOfDay(10, 0));

        Assertions.assertNotNull(emptyTimetable);
        Assertions.assertNotNull(emptyTimetable2);
        Assertions.assertEquals(0, emptyTimetable.size());
        Assertions.assertEquals(0, emptyTimetable2.size());
    }

    @Test
    void testSortingDescendingOrder() {
        // Проверяем, что сортировка идет по убыванию
        Coach coach1 = new Coach("Иванов", "Иван", "Иванович");
        Coach coach2 = new Coach("Петров", "Петр", "Петрович");
        CounterOfTrainings lowCount = new CounterOfTrainings(coach1, 5);
        CounterOfTrainings highCount = new CounterOfTrainings(coach2, 10);

        List<CounterOfTrainings> list = new ArrayList<>();
        list.add(lowCount);
        list.add(highCount);
        list.sort(null);

        Assertions.assertEquals(10, list.getFirst().getCounter());
        Assertions.assertEquals(5, list.getLast().getCounter());
    }

    @Test
    void testGetCountByCoachesIntegration() {
        // Проверяем, как Timetable наполняет и возвращает CounterOfTrainings
        Timetable timetable = new Timetable();
        Coach coachPro = new Coach("Сильнейший", "Атлет", "Тренерович");
        Coach coachJunior = new Coach("Новичков", "Игорь", "Петрович");
        Group group = new Group("Кроссфит", Age.ADULT, 60);

        // Добавляем 2 занятия первому тренеру
        timetable.addNewTrainingSession(new TrainingSession(group, coachPro, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coachPro, DayOfWeek.WEDNESDAY, new TimeOfDay(10, 0)));

        // Добавляем 1 занятие второму тренеру
        timetable.addNewTrainingSession(new TrainingSession(group, coachJunior, DayOfWeek.FRIDAY, new TimeOfDay(12, 0)));

        List<CounterOfTrainings> counterList = timetable.getCountByCoaches();

        Assertions.assertEquals(2, counterList.size());
        Assertions.assertEquals(coachPro, counterList.getFirst().getCoach());
        Assertions.assertEquals(2, counterList.getFirst().getCounter());
    }

    @Test
    void testCompareToEquality() {
        // Проверяем поведение при одинаковом количестве тренировок
        Coach coach1 = new Coach("А", "А", "А");
        Coach coach2 = new Coach("Б", "Б", "Б");

        CounterOfTrainings counterOfTrainings1 = new CounterOfTrainings(coach1, 5);
        CounterOfTrainings counterOfTrainings2 = new CounterOfTrainings(coach2, 5);

        // compareTo должен вернуть 0, если значения равны
        Assertions.assertEquals(0, counterOfTrainings1.compareTo(counterOfTrainings1), "При равных значениях compareTo должен возвращать 0");
    }
}
