# Soccer Simulator
The Java Soccer Simulator is my most in depth and complex programming project. It simulates a soccer game between two teams, providing play-by-play commentary, multiple events, and stat tracking.
## Gameplay (Frontend)
After the two teams are selected, play proceeds one minute at a time. Every minute, the player with the ball can pass, dribble, or shoot. Based on their decisions a number of events can happen from there. With every action, a small graphic of the field is printed along with an arrow indicating ball direction for user aid. The code contains the following elements of soccer:

- Kickoffs
- Throw ins
- Intercepted passes
- Deflected passes
- Corner kicks
- Fouls
- Red and yellow cards
- Uncalled fouls
- Clean tackles
- Goal kicks
- Substitutions
- Free kicks and penalties
- Overtime and penalty shootouts
- Player stamina tracking
- Injuries
## Gameplay (Backend)
The game is primarily run by class Game, which functions as a logic control engine for gameplay. Class Game determines which team has the ball. That team then finds which player has the ball. The player then randomly chooses an action (pass, dribble, shoot) to execute. The executed action has multiple outcomes that determine where the ball moves and which player has it for the next minute, as well as unintentional outcomes such as fouls. Other actions (such as player energy loss) run in parallel with gameplay.
## Stat Tracking
The following stats are tracked for players:

- Shots
- Shots on target
- Goals
- Assists
- Pass attempts
- Successful passes
- Dribble attempts
- Successful dribbles
- Blocks/Interceptions
- Tackles
- Fouls (Unclean tackles)
Additionally, all the above stats are tracked for the two teams as well as team possession.
## Future Updates
Eventually, I hope to implement this code into a web app that provides simulation for a soccer league, not just a single game. When that happens all team data will be transferred to a database, rather than being hardcoded as it currently is. Beyond that, the code is pretty sound and already contains a great deal of functionality and therefore doesn't require many more updates.
