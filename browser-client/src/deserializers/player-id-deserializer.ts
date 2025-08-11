import { CommandDeserializer } from "./CommandDeserializer";

export const deserializePlayerId = (data: Uint8Array): number => {
  const deserializer = new CommandDeserializer(data);
  return deserializer.getUint16();
};
