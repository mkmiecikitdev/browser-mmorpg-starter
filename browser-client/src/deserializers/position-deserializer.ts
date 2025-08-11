import { GlobalPosition } from "../game/models/position-models";
import { CommandDeserializer } from "./CommandDeserializer";
import { readGlobalPos } from "./helpers/backend-data-reader-helper";

export const deserializePosition = (data: Uint8Array): GlobalPosition => {
  const deserializer = new CommandDeserializer(data);
  return readGlobalPos(deserializer);
};
