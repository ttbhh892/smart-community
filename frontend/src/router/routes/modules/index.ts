import global from './global';
import video from './video';
import repair from './repair';
import account from './account';
// import task from './task';
// import traffic from './traffic';
import decision from './decision';
import chat from './chat';
import video_result from './video_result';
// import matp from './matp';
import detect_new from './detect_new';
// import postbacks from './postbacks';
import anomalies from './anomalies';
import residentEcosystem from './residentEcosystem';
import myCommunity from './myCommunity';

export default [
  ...global,
  ...video,
  ...video_result,
  ...repair,
  ...account,
  // ...task,
  ...decision,
  // ...traffic,
  ...chat,
  // ...matp,
  ...detect_new,
  // ...postbacks,
  ...anomalies,
  ...residentEcosystem,
  ...myCommunity,
];
