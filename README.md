# Adventure Book APIs

REST APIs for adventure books game.


## Prerequisites

- **Java 25** 
- **Maven 3.9+**
- **Spring Boot 4.0.0** 

## Getting Started

### 1. Clone/Extract the Project

```bash
cd adventure-book-api
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```


The API will be available at: `http://localhost:8080/api`

## API Endpoints

### Game APIs

| Method | Endpoint | Description          |
|--------|----------|----------------------|
| `GET` | `/api/books` | List all books       |
| `GET` | `/api/books?title=Prisoner` | Search by title      |
| `GET` | `/api/books?author=Daniel` | Search by author     |
| `GET` | `/api/books?category=HORROR` | Search by category   |
| `GET` | `/api/books?difficulty=EASY` | Search by difficulty |
| `GET` | `/api/books/{title}` | Get book details     |
| `POST` | `/api/books/{title}/categories` | Add categories       |
| `DELETE` | `/api/books/{title}/categories` | Remove categories    |
| `POST` | `/api/game/players?name=Alice` | Create player        |
| `POST` | `/api/game/players/{playerId}/books/{bookTitle}` | Start game           |
| `POST` | `/api/game/players/{playerId}/books/{bookTitle}/choices?optionIndex=0` | Make choice          |
| `GET` | `/api/game/players/{playerId}/books/{bookTitle}/current` | Get current section  |
| `GET` | `/api/game/players/{playerId}/books/{bookTitle}/progress` | Get progress         |
| `POST` | `/api/books` | Add new book         |


## Example Usage

### 1. List All Books

```bash
curl http://localhost:8080/api/books
```

### 2. Search Books

```bash
curl "http://localhost:8080/api/books?difficulty=HARD"
curl "http://localhost:8080/api/books?author=Daniel&difficulty=HARD"
```

### 3. Get Book Details

```bash
curl http://localhost:8080/api/books/The%20Prisoner
```

### 4. Add Categories

```bash
curl -X POST http://localhost:8080/api/books/The%20Prisoner/categories \
  -H "Content-Type: application/json" \
  -d '{"categories": ["HORROR", "FICTION"]}'
```

### 5. Remove Categories

```bash
curl -X DELETE http://localhost:8080/api/books/The%20Prisoner/categories \
  -H "Content-Type: application/json" \
  -d '{"categories": ["HORROR"]}'
```

### 6. Create a Player

```bash
curl -X POST "http://localhost:8080/api/game/players?name=Virk"
```

Response:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Virk",
  "health": 10,
  "alive": true,
  "progress": {}
}
```

### 7. Start Game

```bash
curl -X POST http://localhost:8080/api/game/players/550e8400-e29b-41d4-a716-446655440000/books/The%20Prisoner
```

Response:
```json
{
  "sectionId": 1,
  "text": "You wake up in what seems to be a dark prison cell...",
  "type": "BEGIN",
  "options": [
    {
      "description": "You try to open the door",
      "gotoId": 500
    },
    {
      "description": "You look under the bed",
      "gotoId": 20
    }
  ],
  "playerHealth": 10,
  "playerAlive": true
}
```

### 7. Make a Choice

```bash
curl -X POST "http://localhost:8080/api/game/players/550e8400-e29b-41d4-a716-446655440000/books/The%20Prisoner/choices?optionIndex=1"
```

Response:
```json
{
  "sectionId": 20,
  "text": "You don't see anything, it's too dark.",
  "type": "NODE",
  "options": [...],
  "playerHealth": 10,
  "playerAlive": true,
  "consequenceText": null
}
```

### 8. Add a New Book

```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "My New Adventure",
    "author": "Michal Tony",
    "difficulty": "MEDIUM",
    "sections": [
      {
        "id": 1,
        "text": "You enter a mysterious cave...",
        "type": "BEGIN",
        "options": [
          {"description": "Go left", "gotoId": 2},
          {"description": "Go right", "gotoId": 3}
        ]
      },
      {
        "id": 2,
        "text": "You find treasure!",
        "type": "END"
      },
      {
        "id": 3,
        "text": "A dragon appears!",
        "type": "END"
      }
    ]
  }'
```

## Technologies Used

- **Spring Boot 4.0.0** - Application framework
- **Java 25** - Programming language
- **Maven** - Build tool
- **Lombok** - Boilerplate reduction
- **Jackson** - JSON serialization
- **In-Memory Storage** - No database required
