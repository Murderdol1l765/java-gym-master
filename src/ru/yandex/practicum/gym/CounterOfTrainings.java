package ru.yandex.practicum.gym;

public class CounterOfTrainings implements Comparable<CounterOfTrainings> {
    private final Coach coach;
    private final Integer counter;

    public CounterOfTrainings(Coach coach, Integer counter) {
        this.coach = coach;
        this.counter = counter;
    }

    @Override
    public int compareTo(CounterOfTrainings other) {
        return Integer.compare(other.counter, this.counter);
    }

    @Override
    public String toString() {
        return coach + ": " + counter;
    }

    public Integer getCounter() {
        return counter;
    }

    public Coach getCoach() {
        return coach;
    }
}
