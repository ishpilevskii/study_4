package inno.tech.study;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class Lesson12TasksTest {

    private static Comparator<String> sudoComparator = (s1, s2) -> {
        boolean hasSudo1 = s1.toLowerCase().contains("sudo");
        boolean hasSudo2 = s2.toLowerCase().contains("sudo");

        if (hasSudo1 && !hasSudo2) {
            return -1;
        } else if (!hasSudo1 && hasSudo2) {
            return 1;
        } else {
            return 0;
        }
    };

    public static long countGreaterThanFive(Collection<Integer> numbers) {
            if (numbers == null) {
                return 0;
            }
            return numbers.stream()
                    .filter(n -> n != null && n > 5)
                    .count();
        }

    public static Integer[] parseIntegers(String[] strings) {
        return Arrays.stream(strings)
                .filter(s -> s != null && s.matches("-?\\d+"))
                .map(Integer::valueOf)
                .toArray(Integer[]::new);
    }


    @Test
    void sortsNumbersByAbsoluteValueDescending() {
        Integer[] numbers = {321, -400, 650, -900, -500, 783};

        Arrays.sort(numbers, Comparator.comparingInt((Integer a) -> Math.abs(a)).reversed());

        assertThat(numbers).containsExactly(-900, 783, 650, -500, -400, 321);
    }

    @Test
    void putsSudoStringsFirstAndTreatsThemAsEqual() {
        String[] lines = {"apt install", "sudo rm", "ls", "sudo su"};

        Arrays.sort(lines, sudoComparator);

        assertThat(lines).containsExactly("sudo rm", "sudo su", "apt install", "ls");
    }

    @Test
    void countsElementsGreaterThanFive() {
        long count = countGreaterThanFive(List.of(1, 5, 6, 10, 4, 7));

        assertThat(count).isEqualTo(3);
    }

    @Test
    void mapsNumericStringsToIntegersAndDropsTheRest() {
        Integer[] numbers = parseIntegers(new String[]{"10", "abc", "-3", "4b", "0", "12"});

        assertThat(numbers).containsExactly(10, -3, 0, 12);
    }
}
