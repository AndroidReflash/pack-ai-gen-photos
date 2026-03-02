package com.example.pack_ai_gen_photos.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class User {

    private Long id;
    private String displayName;
}
