
@startuml
title Battle for the Kingdom - Complete UML Class Diagram

skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam shadowing false

' ==================================
' APP PACKAGE
' ==================================

package app {
    class Main {
        +main(args: String[]): void
    }
}

' ==================================
' GAME PACKAGE
' ==================================

package game {

    class Game {
        -players: List<Player>
        -board: Board
        -turnManager: TurnManager
        -turnNumber: int
        -gameOver: boolean

        +Game(players: List<Player>, board: Board)
        +start(): void
        +executeAction(action: Action, actor: GameCharacter): String
        +checkVictory(): boolean
        +endTurn(): void
        +getBoard(): Board
        +getCurrentPlayer(): Player
    }

    class Setup {
        +createDefault(): Game
    }

    class Player {
        -name: String
        -characters: List<GameCharacter>

        +Player(name: String)
        +addCharacter(character: GameCharacter): void
        +getCharacters(): List<GameCharacter>
        +hasSurvivors(): boolean
    }

    class TurnManager {
        -currentPlayerIndex: int
        -turnNumber: int

        +getCurrentPlayer(): Player
        +switchPlayer(): void
        +nextTurn(): void
        +getTurnNumber(): int
    }
}

' ==================================
' CHARACTER PACKAGE
' ==================================

package character {

    abstract class GameCharacter {
        #name: String
        #health: int
        #maxHealth: int
        #attackStrength: int
        #movementRange: int
        #position: Position
        #owner: Player
        #inventory: Inventory
        #eliminated: boolean

        +GameCharacter(name: String, owner: Player)
        +move(position: Position): void
        +takeDamage(amount: int): void
        +heal(amount: int): void
        +isAlive(): boolean
        +getPosition(): Position
        +getHealth(): int
        +getOwner(): Player
        +getInventory(): Inventory
        {abstract} +useSpecialAbility(): void
    }

    class Warrior {
        -shieldActive: boolean

        +Warrior(name: String, owner: Player)
        +useSpecialAbility(): void
        +activateShield(): void
        +reduceDamage(amount: int): int
    }

    class Archer {
        -powerShotCooldown: int

        +Archer(name: String, owner: Player)
        +useSpecialAbility(): void
        +powerShot(target: GameCharacter): void
        +updateCooldown(): void
    }

    class Mage {
        -healsRemaining: int

        +Mage(name: String, owner: Player)
        +useSpecialAbility(): void
        +healCharacter(target: GameCharacter): void
    }
}

' ==================================
' ACTION PACKAGE
' ==================================

package action {

    interface Action {
        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }

    class AttackAction {
        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }

    class MoveAction {
        -destination: Position

        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }

    class DefendAction {
        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }

    class SpecialAbilityAction {
        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }

    class UsePotionAction {
        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }

    class TransferItemAction {
        -target: GameCharacter
        -item: Item

        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }

    class PassAction {
        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }
}

' ==================================
' BOARD PACKAGE
' ==================================

package board {

    class Board {
        -rows: int
        -columns: int
        -tiles: Tile[][]
        -pathFinder: PathFinder

        +Board(rows: int, columns: int)
        +initialize(): void
        +getTile(position: Position): Tile
        +placeCharacter(character: GameCharacter): void
        +removeCharacter(character: GameCharacter): void
        +isValidMove(character: GameCharacter, destination: Position): boolean
        +getPathFinder(): PathFinder
        +display(): void
    }

    class Position {
        -row: int
        -column: int

        +Position(row: int, column: int)
        +getRow(): int
        +getColumn(): int
        +equals(other: Object): boolean
    }

    class Tile {
        -position: Position
        -obstacle: boolean
        -character: GameCharacter

        +Tile(position: Position)
        +isOccupied(): boolean
        +hasObstacle(): boolean
        +getCharacter(): GameCharacter
        +setCharacter(character: GameCharacter): void
    }

    class PathFinder {
        +findPath(start: Position, end: Position): List<Position>
        +isPathValid(start: Position, end: Position, range: int): boolean
    }
}

' ==================================
' INVENTORY PACKAGE
' ==================================

package inventory {

    class Inventory {
        -items: List<Item>
        -capacity: int

        +addItem(item: Item): void
        +removeItem(item: Item): void
        +hasItem(item: Item): boolean
        +isFull(): boolean
        +getItems(): List<Item>
    }

    abstract class Item {
        #name: String

        +getName(): String
    }

    class HealthPotion {
        -healingAmount: int

        +HealthPotion()
        +use(target: GameCharacter): void
    }
}

' ==================================
' UI PACKAGE
' ==================================

package ui {

    class ConsoleUI {
        -game: Game

        +ConsoleUI(game: Game)
        +run(): void
        +displayMenu(): void
        +displayBoard(): void
        +displayCharacters(): void
        +selectCharacter(): GameCharacter
        +handleAction(): void
        +displayMessage(message: String): void
    }
}

' ==================================
' EXCEPTION PACKAGE
' ==================================

package exception {

    class GameException {
        +GameException(message: String)
    }

    class InvalidActionException {
        +InvalidActionException(message: String)
    }

    class InvalidMovementException {
        +InvalidMovementException(message: String)
    }
}

' ==================================
' INHERITANCE
' ==================================

GameCharacter <|-- Warrior
GameCharacter <|-- Archer
GameCharacter <|-- Mage

Item <|-- HealthPotion

' ==================================
' ACTION INTERFACE
' ==================================

Action <|.. AttackAction
Action <|.. MoveAction
Action <|.. DefendAction
Action <|.. SpecialAbilityAction
Action <|.. UsePotionAction
Action <|.. TransferItemAction
Action <|.. PassAction

' ==================================
' GAME RELATIONSHIPS
' ==================================

Game *-- Board
Game o-- Player
Game --> TurnManager

Player o-- GameCharacter

' ==================================
' CHARACTER RELATIONSHIPS
' ==================================

GameCharacter --> Position
GameCharacter *-- Inventory
Inventory o-- Item

' ==================================
' BOARD RELATIONSHIPS
' ==================================

Board *-- Tile
Tile --> Position
Tile --> GameCharacter
Board --> PathFinder
PathFinder ..> Position

' ==================================
' ACTION RELATIONSHIPS
' ==================================

Action ..> Game
Action ..> GameCharacter
MoveAction ..> Position
TransferItemAction ..> Item

' ==================================
' UI RELATIONSHIPS
' ==================================

Main ..> Setup
Main ..> Game
Main ..> ConsoleUI

Setup ..> Game
ConsoleUI --> Game
ConsoleUI ..> Action

' ==================================
' EXCEPTION INHERITANCE
' ==================================

GameException <|-- InvalidActionException
GameException <|-- InvalidMovementException

Game ..> GameException

@enduml
