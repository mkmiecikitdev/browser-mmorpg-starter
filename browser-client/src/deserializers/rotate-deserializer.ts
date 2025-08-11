import { CommandDeserializer } from "./CommandDeserializer";

export const deserializeRotate = (data: Uint8Array): number => {
  const deserializer = new CommandDeserializer(data);
  return deserializer.getUint16();
};
