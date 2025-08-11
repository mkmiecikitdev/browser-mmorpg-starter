import { CommandDeserializer } from "./CommandDeserializer";

export const deserializeNewTarget = (data: Uint8Array): number => {
  const deserializer = new CommandDeserializer(data);
  return deserializer.getUint16();
};
