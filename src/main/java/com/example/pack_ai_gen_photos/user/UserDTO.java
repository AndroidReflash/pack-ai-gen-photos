package com.example.pack_ai_gen_photos.user;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserDTO {

    private Long id;
    private String displayName;

    public UserDTO(User user) {
        this.id = user.getId();
        this.displayName = user.getDisplayName();
    }
}
