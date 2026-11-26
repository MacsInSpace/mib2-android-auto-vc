package de.vw.mib.asl.internal.androidauto.target;

import org.dsi.ifc.androidauto2.Constants;
import org.dsi.ifc.navigation.BapManeuverDescriptor;

public class NavTurn {
    private int turnSide;
    private int event;
    private int turnAngle;
    private int turnNumber;

    public NavTurn(int turnSide, int event, int turnAngle, int turnNumber) {
        this.turnSide = turnSide;
        this.event = event;
        this.turnAngle = turnAngle;
        this.turnNumber = turnNumber;
    }

    public int getTurnSide() {
        return turnSide;
    }

    public int getEvent() {
        return event;
    }

    public int getTurnAngle() {
        return turnAngle;
    }

    public int getTurnNumber() {
        return turnNumber;
    }


    public BapManeuverDescriptor toManeuverDescriptor() {
        BapManeuverDescriptor maneuverDescriptor = new BapManeuverDescriptor();

        if (event == Constants.NAVIGATIONTURNEVENT_DEPART) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.DIRECTION_TO_DESTINATION;
            maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_TURN) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.TURN;
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT;
            }
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_SLIGHT_TURN) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.TURN;
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT_SLIGHT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT_SLIGHT;
            }
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_SHARP_TURN) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.TURN;
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT_SHARP;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT_SHARP;
            }
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_OFF_RAMP) {
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.EXIT_LEFT;
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.EXIT_RIGHT;
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT;
            }

            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_ON_RAMP) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.TURN;
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT;
            }

            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_MERGE) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.TURN;
            maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_NAME_CHANGE) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.TURN;
            maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_STRAIGHT) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.TURN;
            maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_FORK) {
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT || turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.FORK_2;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT;
            }
            if (turnSide != Constants.NAVIGATIONTURNSIDE_LEFT && turnSide != Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.FORK_3;
                maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
            }
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_U_TURN) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.UTURN;
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT;
            }
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_ROUNDABOUT_ENTER) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.PREPARE_ROUNDABOUT;
            maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_ROUNDABOUT_EXIT) {
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.EXIT_ROUNDABOUT_TRS_LEFT;
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.EXIT_ROUNDABOUT_TRS_RIGHT;
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT;
            }
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_ROUNDABOUT_ENTER_AND_EXIT) {
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.ROUNDABOUT_TRS_LEFT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.ROUNDABOUT_TRS_RIGHT;
            }
            if (turnAngle >= 1 && turnAngle <= 360) {
                maneuverDescriptor.direction = calculateRoundaboutDirection();
                return maneuverDescriptor;
            }
            // No exit angle (Waze sends none, mib-cluster-map #216): an angle
            // of 0 came out as VW 128, a U-turn, at every roundabout. With
            // the exit number, draw the roundabout's exits spread evenly and
            // point at that exit, so counting the exits on the pictogram
            // gives the number the phone says. Without either: the
            // roundabout symbol alone, no direction.
            if (turnNumber >= 1 && turnNumber <= 12) {
                roundaboutByExitNumber(maneuverDescriptor);
                return maneuverDescriptor;
            }
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.PREPARE_ROUNDABOUT;
            maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
            return maneuverDescriptor;
        }

        if (event == Constants.NAVIGATIONTURNEVENT_DESTINATION) {
            maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.NEAR_DESTINATION;
            if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.LEFT;
            }
            if (turnSide == Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.RIGHT;
            }
            if (turnSide != Constants.NAVIGATIONTURNSIDE_LEFT && turnSide != Constants.NAVIGATIONTURNSIDE_RIGHT) {
                maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
            }
            return maneuverDescriptor;
        }

        maneuverDescriptor.mainElement = ManeuverDescriptorMainElement.NO_SYMBOL;
        maneuverDescriptor.direction = ManeuverDescriptorDirection.STRAIGHT;
        return maneuverDescriptor;
    }

    /*
     * Exits 1..arms-1 at equal angles from the entry (arms counts the entry):
     * at least a four-arm roundabout, so exits 1-3 come out right, straight
     * and left as on most roundabouts; more exits, more arms, and the
     * phone's exit is never drawn as a U-turn. The other exits go in as side
     * streets so their count is on the pictogram.
     */
    private void roundaboutByExitNumber(BapManeuverDescriptor maneuverDescriptor) {
        int arms = turnNumber < 3 ? 4 : turnNumber + 1;
        if (arms < 4) {
            arms = 4;
        }
        byte[] side = new byte[arms - 2];
        int n = 0;
        for (int k = 1; k < arms; ++k) {
            int vw = toVwDirection((k * 360) / arms);
            if (k == turnNumber) {
                maneuverDescriptor.direction = vw;
            } else if (n < side.length) {
                side[n++] = (byte) vw;
            }
        }
        maneuverDescriptor.sideStreets = side;
    }

    private int calculateRoundaboutDirection() {
        return toVwDirection(turnAngle);
    }

    private int toVwDirection(int turnAngle) {
        // Android "right" through roundabout is 90 maps to VW 192
        // Android "straight" through roundabout is 180 maps to VW 0
        // Android "left" through roundabout is 270 maps to VW 64
        // Android "uturn" through roundabout is 360 maps to VW 128

        // Android range from 0-360, VW range from 0-256
        // Seems like VW supports increments of 16 (0, 16, 32, 48, 64, and so on)
        // possibly more, but that's detailed enough.
        //
        // Android measures the exit angle from the entry in the direction of
        // travel. The values above hold for anticlockwise roundabouts
        // (right-hand traffic, side RIGHT). On clockwise roundabouts (side
        // LEFT: UK, Ireland, Australia) the first exit, 90, is on the left,
        // so the angle is mirrored before the mapping; without it the
        // cockpit showed left and right swapped (#24).
        int angle = turnAngle;
        if (turnSide == Constants.NAVIGATIONTURNSIDE_LEFT) {
            angle = 360 - turnAngle;
        }
        return ((((180 + (360 / (16 * 2)) + angle) % 360) * 16) / 360) * 16;
    }

    public boolean equals(Object obj) {
        if (this == obj) return true; // Check if the objects are the same
        if (obj == null || getClass() != obj.getClass()) return false; // Check for null and class type

        NavTurn navTurn = (NavTurn) obj;

        if (turnSide != navTurn.turnSide) return false;
        if (event != navTurn.event) return false;
        if (turnAngle != navTurn.turnAngle) return false;
        return turnNumber == navTurn.turnNumber;
    }

    public int hashCode() {
        int result = turnSide;
        result = 31 * result + event;
        result = 31 * result + turnAngle;
        result = 31 * result + turnNumber;
        return result;
    }
}
