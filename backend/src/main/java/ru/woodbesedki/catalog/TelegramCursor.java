package ru.woodbesedki.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class TelegramCursor {
 @Id Long id=1L;
 long nextOffset;
 protected TelegramCursor() {}
 TelegramCursor(long botId) { this.id=botId; }
}
