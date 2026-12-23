package ru.stokotnomu.questions;

import ru.stokotnomu.model.Question;
import java.util.List;

public interface QuestionRepository { List<Question> load() throws QuestionLoadException; }
