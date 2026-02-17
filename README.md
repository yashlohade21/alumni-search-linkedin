# Alumni LinkedIn Searcher

A Spring Boot REST API that searches for alumni profiles from LinkedIn using the PhantomBuster automation service. Search by university, designation, and graduation year, then store and retrieve results from a PostgreSQL database.

## Prerequisites

- **Java 17** or higher
- **PostgreSQL** database server
- **PhantomBuster** account with an API key and a configured LinkedIn scraping agent

## Step-by-Step Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd alumni-linkedin-searcher
```

### 2. Set Up PostgreSQL Database

Make sure PostgreSQL is running, then create the database and user:

```sql
CREATE DATABASE alumni_db;
CREATE USER alumni_user WITH PASSWORD 'alumni_pass';
GRANT ALL PRIVILEGES ON DATABASE alumni_db TO alumni_user;
```

> The application will automatically create the required tables on first run.

### 3. Configure Application Properties

Open `src/main/resources/application.properties` and update the following values:

**Database** (update if your credentials differ):

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/alumni_db
spring.datasource.username=alumni_user
spring.datasource.password=alumni_pass
```

**PhantomBuster** (required - replace with your actual credentials):

```properties
phantombuster.api.key=YOUR_PHANTOMBUSTER_API_KEY
phantombuster.agent.id=YOUR_PHANTOMBUSTER_AGENT_ID
```

### 4. Build the Project

```bash
./mvnw clean install
```

On Windows:

```bash
mvnw.cmd clean install
```

### 5. Run the Application

```bash
./mvnw spring-boot:run
```

Or build a JAR and run it:

```bash
./mvnw clean package
java -jar target/searcher-0.0.1-SNAPSHOT.jar
```

The application starts at **http://localhost:8080**.

### 6. Run Tests

```bash
./mvnw test
```

## API Endpoints

### Search Alumni

```
POST /api/alumni/search
Content-Type: application/json
```

**Request Body:**

```json
{
  "university": "IIT Bombay",
  "designation": "Software Engineer",
  "passoutYear": "2020"
}
```

| Field        | Required | Description              |
|--------------|----------|--------------------------|
| university   | Yes      | University name          |
| designation  | Yes      | Job title to search for  |
| passoutYear  | No       | Graduation year          |

**Response:**

```json
{
  "status": "success",
  "data": [
    {
      "name": "John Doe",
      "currentRole": "Software Engineer",
      "university": "IIT Bombay",
      "location": "Mumbai, India",
      "linkedinHeadline": "Software Engineer at Google",
      "passoutYear": 2020
    }
  ]
}
```

### Get All Alumni

```
GET /api/alumni/all
```

Returns all previously searched and stored alumni records.

## Tech Stack

- **Spring Boot 3.5.0** - REST API framework
- **Spring Data JPA** - Database access
- **PostgreSQL** - Database
- **PhantomBuster API** - LinkedIn data extraction
- **Lombok** - Boilerplate reduction
- **JUnit 5 & Mockito** - Testing
- **Maven** - Build tool

## Notes

- Search requests may take several minutes while polling PhantomBuster for results.
- A valid PhantomBuster account and configured LinkedIn scraping agent are required for the search functionality to work.
