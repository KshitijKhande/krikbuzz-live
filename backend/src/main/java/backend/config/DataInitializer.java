
package backend.config;

import backend.entity.Match;
import backend.repository.MatchRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeMatches(MatchRepository repository) {
        return args -> {

            if (repository.count() == 0) {

                Match match1 = new Match();
                match1.setTeamA("India");
                match1.setTeamB("Australia");
                match1.setStatus("LIVE");
                match1.setTotalOvers(20);

                Match match2 = new Match();
                match2.setTeamA("England");
                match2.setTeamB("South Africa");
                match2.setStatus("UPCOMING");
                match2.setTotalOvers(20);

                repository.save(match1);
                repository.save(match2);
            }
        };
    }
}
