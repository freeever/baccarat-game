# Change Log
All notable changes to this project will be documented in this file.

## [1.0] - 2024-04-29
### Added
- REST service to play number of shoes (8 decks of cards per shoe)
  - Basic amount change: WIN - Next Amount, LOOSe - Same Amount. This rule might be impacted by the later rules
  - Start from start amount (10) for each shoe
  - For 0 1 0 1 group, next amount is the amount prior to the first 0 in the group
  - When consequent 2 wins, the next amount is the same as the 2nd win amount
  - For consequent 3 or more wins, go backwards to offset until WIN - LOOSE == 0
    - If next (backwards) is "1" and then "0", by pass them and repeat checking this "0 1" group until no more this pair. 
      Then get the amount that is prior to the last found pair, and take the next amount in BET_AMOUNTS as the next bet amount. 
    - If no "0 1" pair is found, get the prior amount, and and take the next amount in BET_AMOUNTS as the next bet amount.

### Changed
- First release

## Test Result
- Negative!!! For the test of 20 tests x (10shoes/day x 22days/month * 12months/year * 5years), both BET_ON_PLAYER and BET_ON_BANKER are loosing money!!!

## [2.0] - 2024-05-01
### Added
- TBD

## [0.0.1] - 2016-10-22
### Added
- TBD
