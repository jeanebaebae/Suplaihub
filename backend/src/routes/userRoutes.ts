import Router from 'express';
import { getProfile, updateProfile, uploadAvatar } from '../controllers/userController.js';
import { authenticateToken } from '../middlewares/authMiddleware.js';

const router = Router();

router.use(authenticateToken);

router.get('/me', getProfile);
router.put('/me', updateProfile);
router.post('/me/avatar', uploadAvatar);

export default router;
