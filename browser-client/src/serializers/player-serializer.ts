import { ServerCommandType } from "./server-command-types";

export const serializePlayerId = (playerId: number): ArrayBuffer => {
  const command = new ArrayBuffer(3);
  const view = new DataView(command);
  view.setUint8(0, ServerCommandType.GetPlayer);
  view.setUint16(1, playerId);
  return command;
};
