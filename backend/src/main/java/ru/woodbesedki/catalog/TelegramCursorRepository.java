package ru.woodbesedki.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

interface TelegramCursorRepository extends JpaRepository<TelegramCursor,Long> {}
