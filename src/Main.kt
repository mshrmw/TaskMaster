import kotlin.random.Random

val availableCategories = mutableListOf("Работа", "Личное", "Учеба", "Здоровье", "Финансы")
var completedTasks: Int = 0

data class Task(
    private val id: Int,
    var title: String,
    var description: String = "",
    var priority: String,
    var dueDate: String,
    var isCompleted: Boolean,
    var category: String,
    private val createdAt: String
) {
    fun getId(): Int = id
    fun getCreatedAt(): String = createdAt
    companion object {
        private var lastId = 0
        fun getNextId(): Int = ++lastId
        fun getCurrentDate(): String {
            return java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        }
    }
    override fun toString(): String {
        val status = if (isCompleted) "✅" else "⏳"
        val priorityColor = when (priority) {
            "Срочный" -> "\uD83D\uDD34"
            "Высокий" -> "\uD83D\uDFE0\uFE0F"
            "Средний" -> "\uD83D\uDFE1\uFE0F"
            "Низкий" -> "\uD83D\uDD35"
            else -> "⚫"
        }

        return """
        $status $priorityColor [$id] $title
           ${if (description.isNotBlank()) "📄 $description" else ""}
           ⏰ Создано: $createdAt | Выполнить до: $dueDate
           $priorityColor Приоритет: $priority
           📂 Категория: $category
        """.trimIndent()
    }
}

fun showAllTasks(tasks: MutableList<Task>) {
    if (tasks.isEmpty()) {
        println("😔 Список задач пуст...")
        return
    }
    println("=== 📋 СПИСОК ЗАДАЧ ===")
    println("Всего задач: ${tasks.size}")

    val sortedTasks = tasks.sortedBy { it.category }
    var currentCategory = ""
    for (task in sortedTasks) {
        if (task.category != currentCategory) {
            currentCategory = task.category
            println("\n📂 КАТЕГОРИЯ: $currentCategory")
            println("────────────────────────")
        }
        println(task)
        println()
    }
}

fun addTask(tasks: MutableList<Task>) {
    var success = false

    while (!success) {
        try {
            println("Введите название задачи: ")
            val titleTask: String = readlnOrNull() ?: ""
            if (titleTask.isBlank()) {
                throw IllegalArgumentException("Название задачи не может быть пустым")
            }

            println("Введите описание задачи: (необязательно)")
            val descriptionTask: String = readlnOrNull() ?: ""

            var priorityTask = ""
            var priorityValid = false
            while (!priorityValid) {
                try {
                    println("Выберите приоритет:\n1. Низкий\n2. Средний\n3. Высокий\n4. Срочный\nВаш выбор (1-4):")
                    val priorityInput = readln()
                    val priorityInt: Int = priorityInput.toInt()
                    priorityTask = when (priorityInt) {
                        1 -> "Низкий"
                        2 -> "Средний"
                        3 -> "Высокий"
                        4 -> "Срочный"
                        else -> throw IllegalArgumentException("Приоритет должен быть от 1 до 4")
                    }
                    priorityValid = true
                } catch (e: NumberFormatException) {
                    println("Ошибка: введите корректное число")
                } catch (e: IllegalArgumentException) {
                    println("Ошибка: ${e.message}")
                }
            }

            var categoryTask = ""
            var categoryValid = false
            while (!categoryValid) {
                try {
                    println("Доступные категории:")
                    for (i in 0 until availableCategories.size) {
                        println("${i + 1}. ${availableCategories[i]}")
                    }
                    println("${availableCategories.size + 1}. Создать новую категорию")
                    print("Ваш выбор (1-${availableCategories.size + 1}): ")

                    val categoryInput = readln()
                    val categoryChoice: Int = categoryInput.toInt()

                    if (categoryChoice >= 1 && categoryChoice <= availableCategories.size) {
                        categoryTask = availableCategories[categoryChoice - 1]
                        categoryValid = true
                    } else if (categoryChoice == availableCategories.size + 1) {
                        println("Введите название новой категории: ")
                        val newCategory = readlnOrNull() ?: ""
                        if (newCategory.isBlank()) {
                            throw IllegalArgumentException("Название категории не может быть пустым")
                        }
                        if (availableCategories.contains(newCategory)) {
                            throw IllegalArgumentException("Категория '$newCategory' уже существует")
                        }
                        availableCategories.add(newCategory)
                        categoryTask = newCategory
                        categoryValid = true
                    } else {
                        throw IllegalArgumentException("Выберите число от 1 до ${availableCategories.size + 1}")
                    }
                } catch (e: NumberFormatException) {
                    println("Ошибка: введите корректное число")
                } catch (e: IllegalArgumentException) {
                    println("Ошибка: ${e.message}")
                }
            }

            var dueDate = ""
            var dateValid = false
            while (!dateValid) {
                try {
                    println("Введите дату выполнения (дд.мм.гггг или Enter для сегодня)")
                    val dueDateInput = readlnOrNull() ?: ""
                    dueDate = if (dueDateInput.isBlank()) {
                        val today = java.time.LocalDate.now()
                        today.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                    } else {
                        if (!dueDateInput.matches(Regex("\\d{2}\\.\\d{2}\\.\\d{4}"))) {
                            throw IllegalArgumentException("Дата должна быть в формате дд.мм.гггг")
                        }
                        dueDateInput
                    }
                    dateValid = true
                } catch (e: IllegalArgumentException) {
                    println("Ошибка: ${e.message}")
                }
            }

            val newTask = Task(
                id = Task.getNextId(),
                title = titleTask,
                description = descriptionTask,
                priority = priorityTask,
                dueDate = dueDate,
                isCompleted = false,
                category = categoryTask,
                createdAt = Task.getCurrentDate()
            )
            tasks.add(newTask)
            println("Задача '${newTask.title}' успешно добавлена! с ID: ${newTask.getId()}")
            success = true
        } catch (e: IllegalArgumentException) {
            println("Ошибка: ${e.message}")
        } catch (e: Exception) {
            println("Неизвестная ошибка: ${e.message}")
        }
    }
}

fun markTaskComplete(tasks: MutableList<Task>) {
    if (tasks.isEmpty()) {
        println("😔 Список задач пуст")
        return
    }
    showAllTasks(tasks)
    var success = false
    while (!success) {
        println("Введите ID задачи, которую Вы выполнили:")
        try {
            val idTask: Int = readlnOrNull()!!.toInt()
            val task = tasks.find { it.getId() == idTask }
            if (task == null) {
                println("Ошибка: задача с ID $idTask не найдена")
                return
            }
            if (task.isCompleted) {
                println("Задача '${task.title}' уже была выполнена")
            } else {
                task.isCompleted = true
                println("Задача '${task.title}' отмечена как выполненная!")
                tasks.remove(task)
                completedTasks++
                success = true
            }
        }
        catch (e: NumberFormatException) {
            println("Ошибка: введите корректное число")
        }
        catch (e: NullPointerException) {
            println("Ошибка: введите ID")
        }
        catch (e: Exception) {
            println("Неизвестная ошибка: ${e.message}")
        }
    }
}

fun editTask(tasks: MutableList<Task>) {
    if (tasks.isEmpty()) {
        println("😔 Список задач пуст...")
        return
    }
    showAllTasks(tasks)
    var success = false
    while (!success) {
        try {
            var taskEdit: Task? = null
            while (taskEdit == null) {
                println("Введите ID задачи для редактирования:")
                val input = readlnOrNull()
                if (input.isNullOrBlank()) {
                    println("Ошибка: введите ID")
                    continue
                }
                val idTaskForEdit = input.toInt()
                taskEdit = tasks.find { it.getId() == idTaskForEdit }
                if (taskEdit == null) {
                    println("Ошибка: задача с ID $idTaskForEdit не найдена")
                }
            }
            var choice = 0
            while (choice !in 1..5) {
                println("Выберите, что хотите изменить:")
                println("1. Название")
                println("2. Описание")
                println("3. Приоритет")
                println("4. Дата выполнения")
                println("5. Категорию")
                print("Ваш выбор (1-5): ")
                val choiceInput = readlnOrNull()
                choice = choiceInput?.toIntOrNull() ?: -1
                if (choice !in 1..5) {
                    println("Ошибка: выберите число от 1 до 5")
                }
            }
            when (choice) {
                1 -> {
                    var newTitle = ""
                    while (newTitle.isBlank()) {
                        println("Введите новое название:")
                        newTitle = readlnOrNull() ?: ""
                        if (newTitle.isBlank()) {
                            println("Ошибка: название не может быть пустым")
                        }
                    }
                    taskEdit.title = newTitle
                }
                2 -> {
                    println("Введите новое описание (Enter чтобы оставить пустым):")
                    val newDescription = readlnOrNull() ?: ""
                    taskEdit.description = newDescription
                }
                3 -> {
                    var newPriority = ""
                    while (newPriority.isEmpty()) {
                        println("Выберите новый приоритет:")
                        println("1. Срочный")
                        println("2. Высокий")
                        println("3. Средний")
                        println("4. Низкий")
                        print("Ваш выбор (1-4): ")
                        val priorityInput = readlnOrNull()
                        newPriority = when (priorityInput?.toIntOrNull()) {
                            1 -> "Срочный"
                            2 -> "Высокий"
                            3 -> "Средний"
                            4 -> "Низкий"
                            else -> {
                                println("Ошибка: выберите число от 1 до 4")
                                ""
                            }
                        }
                    }
                    taskEdit.priority = newPriority
                }
                4 -> {
                    var newDueDate = ""
                    while (newDueDate.isEmpty()) {
                        println("Введите новую дату выполнения (дд.мм.гггг или Enter для сегодня):")
                        val dateInput = readlnOrNull() ?: ""
                        newDueDate = if (dateInput.isBlank()) {
                            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                        } else {
                            if (!dateInput.matches(Regex("\\d{2}\\.\\d{2}\\.\\d{4}"))) {
                                println("Ошибка: дата должна быть в формате дд.мм.гггг")
                                ""
                            } else {
                                dateInput
                            }
                        }
                    }
                    taskEdit.dueDate = newDueDate
                }
                5 -> {
                    var newCategory = ""
                    while (newCategory.isEmpty()) {
                        println("Доступные категории:")
                        availableCategories.forEachIndexed { index, category -> println("${index + 1}. $category")
                        }
                        println("${availableCategories.size + 1}. Создать новую категорию")
                        print("Ваш выбор (1-${availableCategories.size + 1}): ")
                        val categoryInput = readlnOrNull()
                        val categoryChoice = categoryInput?.toIntOrNull() ?: -1
                        newCategory = when {
                            categoryChoice in 1..availableCategories.size -> availableCategories[categoryChoice - 1]
                            categoryChoice == availableCategories.size + 1 -> {
                                var newCat = ""
                                while (newCat.isEmpty()) {
                                    println("Введите название новой категории:")
                                    newCat = readlnOrNull() ?: ""
                                    if (newCat.isBlank()) {
                                        println("Ошибка: название категории не может быть пустым")
                                    } else if (availableCategories.contains(newCat)) {
                                        println("Ошибка: категория '$newCat' уже существует")
                                        newCat = ""
                                    } else {
                                        availableCategories.add(newCat)
                                    }
                                }
                                newCat
                            }
                            else -> {
                                println("Ошибка: выберите число от 1 до ${availableCategories.size + 1}")
                                ""
                            }
                        }
                    }
                    taskEdit.category = newCategory
                }
            }
            println("Задача успешно отредактирована!")
            println("\n📋 Отредактированная задача:")
            println(taskEdit)
            success = true
        } catch (e: NumberFormatException) {
            println("Ошибка: введите корректное число")
        } catch (e: Exception) {
            println("Ошибка: ${e.message}")
        }
    }
}

fun deleteTask(tasks: MutableList<Task>){
    if (tasks.isEmpty()) {
        println("😔 Список задач пуст...")
        return
    }
    showAllTasks(tasks)
    var success = false
    while (!success) {
        try {
            var taskToDelete: Task? = null
            while (taskToDelete == null) {
                println("Введите ID задачи для удаления:")
                val input = readlnOrNull()
                if (input.isNullOrBlank()) {
                    println("Ошибка: введите ID")
                    continue
                }
                val idTaskForDelete = input.toInt()
                taskToDelete = tasks.find { it.getId() == idTaskForDelete }
                if (taskToDelete == null) {
                    println("Ошибка: задача с ID $idTaskForDelete не найдена")
                }
            }
            var confirmed = false
            while (!confirmed) {
                println("Вы точно хотите удалить задачу '${taskToDelete.title}'? (да/нет)")
                val answer = readlnOrNull()?.lowercase()
                when (answer) {
                    "да", "д", "yes", "y" -> {
                        tasks.remove(taskToDelete)
                        println("Задача '${taskToDelete.title}' успешно удалена!")
                        confirmed = true
                        success = true
                    }
                    "нет", "н", "no", "n" -> {
                        println("Удаление отменено")
                        confirmed = true
                        success = true
                    }
                    else -> {
                        println("Ошибка: введите 'да' или 'нет'")
                    }
                }
            }
        } catch (e: NumberFormatException) {
            println("Ошибка: введите корректное число")
        } catch (e: Exception) {
            println("Ошибка: ${e.message}")
        }
    }
}

fun searchTask(tasks: MutableList<Task>) {
    if (tasks.isEmpty()) {
        println("😔 Список задач пуст...")
        return
    }
    var searchSuccess = false
    while (!searchSuccess) {
        try {
            println("\nПоиск задач")
            println("1. Поиск по названию")
            println("2. Поиск по описанию")
            println("0. Назад")
            print("Выберите тип поиска (0-2): ")
            val searchType = readlnOrNull()?.toIntOrNull()
            when (searchType) {
                0 -> {
                    println("Возврат в главное меню...")
                    return
                }
                1, 2 -> {
                    print("Введите поисковый запрос: ")
                    val query = readlnOrNull()?.trim()
                    if (query.isNullOrBlank()) {
                        println("Ошибка: поисковый запрос не может быть пустым")
                        continue
                    }
                    val foundTasks = when (searchType) {
                        1 -> tasks.filter {
                            it.title.contains(query, ignoreCase = true)
                        }
                        2 -> tasks.filter {
                            it.description.contains(query, ignoreCase = true)
                        }
                        else -> emptyList()
                    }
                    if (foundTasks.isEmpty()) {
                        println("\nПо запросу '$query' ничего не найдено")
                    } else {
                        println("\nНайдено задач: ${foundTasks.size}")
                        foundTasks.forEach { task -> println(task)
                        }
                    }
                    searchSuccess = true
                }
                else -> println("Ошибка: выберите число от 0 до 2")
            }
        } catch (e: Exception) {
            println("Ошибка: ${e.message}")
        }
    }
}

fun generateSampleTasks(tasks: MutableList<Task>) {
    data class TaskTemplate(
        val title: String,
        val category: String,
        val commonPriority: String,
        val description: String = ""
    )

    val taskTemplates = listOf(
        TaskTemplate("Подготовить отчет", "Работа", "Высокий", "Сбор и анализ данных"),
        TaskTemplate("Записаться на прием к врачу", "Здоровье", "Средний", "Плановый медицинский осмотр"),
        TaskTemplate("Изучить Kotlin", "Учеба", "Средний", "Программирование"),
        TaskTemplate("Оплатить коммуналку", "Финансы", "Срочный", "Квартплата и электричество"),
        TaskTemplate("Купить продукты", "Личное", "Низкий", "Покупка продуктов на неделю"),
        TaskTemplate("Подготовить презентацию", "Работа", "Высокий", "Для встречи"),
        TaskTemplate("Сходить в спортзал", "Здоровье", "Средний", "Кардио тренировка"),
        TaskTemplate("Прочитать книгу", "Учеба", "Низкий", "Художественная литература")
    )
    println("Генерация примеров задач...")
    taskTemplates.forEach { template ->
        val priority = if (Random.nextBoolean()) template.commonPriority
        else listOf("Низкий", "Средний", "Высокий", "Срочный").random()
        val isCompleted = Random.nextInt(4) == 0
        val dueDate = java.time.LocalDate.now().plusDays(Random.nextLong(1, 21)).format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))

        val task = Task(
            id = Task.getNextId(),
            title = template.title,
            description = template.description,
            priority = priority,
            dueDate = dueDate,
            isCompleted = isCompleted,
            category = template.category,
            createdAt = Task.getCurrentDate()
        )
        tasks.add(task)
    }
    println("Добавлено ${taskTemplates.size} примеров задач!")
}

fun showStatistics(tasks: MutableList<Task>) {
    if (tasks.isEmpty()) {
        println("😔 Нет задач")
        return
    }
    val total = tasks.size
    val completed = tasks.count { it.isCompleted }
    val active = total - completed
    val percent = if (total > 0) (completed.toDouble() / total * 100).toInt() else 0
    println("\n📊 СТАТИСТИКА")
    println("Всего задач: $total")
    println("✅ Выполнено: $completed")
    println("⏳ Активных: $active")
    println("📈 Готовых: $percent%")
}

fun main() {
    val tasks = mutableListOf<Task>()
    println("Система управления задачами")
    var n:Int = -1
    while (n != 0)
    {
        println("1 - Показать все задачи")
        println("2 - Добавить задачу")
        println("3 - Отметить задачу выполненной")
        println("4 - Редактировать задачу")
        println("5 - Удалить задачу")
        println("6 - Поиск задач")
        println("7 - Статистика")
        println("8 - Сгенерировать примеры задач")
        println("0 - Выход")
        println("----------------------------")
        println("Выберите действие (0-8)")
        try {
            n = readLine()!!.toInt()
            if (n !in 0..8) {
                throw IllegalArgumentException("Ошибка: число должно быть в диапазоне от 0 до 8")
            }
            when (n) {
                0 -> println("Выход из программы...")
                1 -> showAllTasks(tasks)
                2 -> addTask(tasks)
                3 -> markTaskComplete(tasks)
                4 -> editTask(tasks)
                5 -> deleteTask(tasks)
                6 -> searchTask(tasks)
                7 -> showStatistics(tasks)
                8 -> generateSampleTasks(tasks)
            }
        }
        catch (e: NumberFormatException)
        {
            println("Ошибка: введите корректное число")
            n = -1
        }
        catch (e: NullPointerException) {
            println("Ошибка: ввод не может быть пустым")
            n = -1
        }
        catch (e: Exception) {
            println(e.message)
            n = -1
        }
        finally {
            println("Нажмите Enter для продолжения...")
            readlnOrNull()
        }
    }
}