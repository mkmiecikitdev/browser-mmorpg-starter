import MapEditorField from "./MapEditorField";

export interface MEPosition {
  x: number;
  y: number;
}

export interface MEMonster {
  typeId: number;
  respawnTimeInSec: number;
}

export interface MEField {
  position: MEPosition;
  tileTypeId: number;
  obstacleTypeId: number | null;
  monster: MEMonster | null;
}

export interface MapJSON {
  playerSpawnPos: MEPosition;
  map: MEField[];
}

export interface MESaveMetadata {
  playerRespawnPos: MEPosition;
}

export interface MESaveData {
  metadata: MESaveMetadata;
  map: MapEditorField[][];
}
