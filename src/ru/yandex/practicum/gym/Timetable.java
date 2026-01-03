package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private HashMap<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable;
    private HashMap<Coach, Integer> coachesCounter;

    public Timetable() {
        this.timetable = new HashMap<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>>();
        this.coachesCounter = new HashMap<Coach, Integer>();
    }

    public void addNewTrainingSession(TrainingSession trainingSession) {
        //сохраняем занятие в расписании
        DayOfWeek dayOfWeek = trainingSession.getDayOfWeek();
        TimeOfDay timeOfDay = trainingSession.getTimeOfDay();

        TreeMap<TimeOfDay, List<TrainingSession>> trainingsListOnCurrentDay = timetable.get(dayOfWeek);
        if (trainingsListOnCurrentDay == null) {
            trainingsListOnCurrentDay = new TreeMap<>();
            timetable.put(dayOfWeek, trainingsListOnCurrentDay);
        }

        List<TrainingSession> currentTrainingsListOnTime = trainingsListOnCurrentDay.get(timeOfDay);
        if (currentTrainingsListOnTime == null) {
            currentTrainingsListOnTime = new ArrayList<>();
            trainingsListOnCurrentDay.put(timeOfDay, currentTrainingsListOnTime);
        }

        Coach currentCoach = trainingSession.getCoach();
        coachesCounter.put(currentCoach, coachesCounter.getOrDefault(currentCoach, 0) + 1);
        currentTrainingsListOnTime.add(trainingSession);
    }

    public TreeMap<TimeOfDay, List<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        //как реализовать, тоже непонятно, но сложность должна быть О(1)
        return timetable.getOrDefault(dayOfWeek, new TreeMap<>());
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        //как реализовать, тоже непонятно, но сложность должна быть О(1)
        TreeMap<TimeOfDay, List<TrainingSession>> dayTrainingSessions = timetable.get(dayOfWeek);
        if (dayTrainingSessions == null) {
            return Collections.emptyList();
        }
        List<TrainingSession> trainingSessionsInCurrentTime = dayTrainingSessions.get(timeOfDay);

        return trainingSessionsInCurrentTime != null ? trainingSessionsInCurrentTime : Collections.emptyList();
    }

    List<CounterOfTrainings> getCountByCoaches() {
        List<CounterOfTrainings> counterOfTrainingsList = new ArrayList<CounterOfTrainings>();
        for (Coach coach: coachesCounter.keySet()) {
            CounterOfTrainings counterOfTrainings = new CounterOfTrainings(coach, coachesCounter.get(coach));
            counterOfTrainingsList.add(counterOfTrainings);
        }
        counterOfTrainingsList.sort(null);

        return counterOfTrainingsList;
    }
}
