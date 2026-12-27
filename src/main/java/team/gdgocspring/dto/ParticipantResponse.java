package team.gdgocspring.dto;

import lombok.Getter;
import team.gdgocspring.domain.User;

@Getter
public class ParticipantResponse {

    private final String name;
    private final boolean leader;

    public ParticipantResponse(User participant, boolean leader){
        this.name = participant.getName();
        this.leader = leader;
    }
}