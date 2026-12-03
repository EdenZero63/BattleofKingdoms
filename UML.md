startuml
title Battle for the Kingdom - Complete Package Diagram

skinparam packageStyle rectangle
skinparam shadowing false
skinparam classAttributeIconSize 0

package "app" {
    class Main {
        +main(args: String[]): void
    }
}

package "game" {
    class Game
    class Setup {
        +createDefault(): Game
    }
    class Player
    class TurnManager
}

package "character" {
    abstract class GameCharacter
    class Warrior
    class Archer
    class Mage
}

package "action" {
    interface Action {
        +execute(game: Game, actor: GameCharacter): String
        +getName(): String
    }

    class AttackAction
    class DefendAction
    class MoveAction
    class SpecialAbilityAction
    class UsePotionAction
    class TransferItemAction
    class PassAction
}

package "board" {
    class Board
    class Position
    class Tile
    class Obstacle
    class PathFinder
}

package "inventory" {
    class Inventory
    abstract class Item
    class HealthPotion
}

package "ui" {
    class ConsoleUI
}

package "exception" {
    class GameException
    class InvalidActionException
    class InvalidMovementException
}

' Application dependencies
Main ..> Game
Main ..> Setup
Main ..> ConsoleUI

' Game dependencies
Game --> Player
Game --> Board
Game --> TurnManager
Setup ..> Game
Setup ..> Board
Setup ..> Player

' Character inheritance
GameCharacter <|-- Warrior
GameCharacter <|-- Archer
GameCharacter <|-- Mage

' Character relationships
GameCharacter --> Position
GameCharacter --> Inventory
Inventory o-- Item
Item <|-- HealthPotion

' Action implementations
Action <|.. AttackAction
Action <|.. DefendAction
Action <|.. MoveAction
Action <|.. SpecialAbilityAction
Action <|.. UsePotionAction
Action <|.. TransferItemAction
Action <|.. PassAction

' Action dependencies
Action ..> Game
Action ..> GameCharacter

' Board relationships
Board *-- Tile
Tile --> Position
Tile --> GameCharacter
Board --> PathFinder
PathFinder ..> Position

' UI dependencies
ConsoleUI --> Game
ConsoleUI ..> Action

' Exception inheritance
GameException <|-- InvalidActionException
GameException <|-- InvalidMovementException

Action ..> GameException

@enduml
