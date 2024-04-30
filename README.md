# Baccarat Game Simulator
This is a demo solution for simulating the Baccarat game

+ baccarat-api: Backend service application
+ baccarat-game-ui: Frontend Angular application

## Get started

### Clone the repo

```shell
git clone git@github.com:freeever/baccarat-game.git
cd baccarat-game
```

### Build and launch backend API application

```shell
cd baccarat-api
mvn clean install
mvnw spring-boot:run
```

### Test
```shell
curl http://localhost:8080/welcome
```
Expected response: Welcome to Baccarat Game!

### Build and launch frontend Angular application

```shell
npm install
npm start
```

Open your browser on http://localhost:4200
