package ua.edu.traveler.service;

import java.util.UUID;

/** Хто виконує дію. Сервіси не залежать від Spring Security, тому отримують лише id і ознаку адміністратора. */
public record Viewer(UUID id, boolean admin) {

    public static final Viewer GUEST = new Viewer(null, false);

    public boolean owns(UUID ownerId) {
        return id != null && id.equals(ownerId);
    }
}
