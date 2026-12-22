import { Response } from "express";
import fs from "fs";
import path from "path";
import crypto from "crypto";
import { AuthenticatedRequest } from "../middlewares/authMiddleware.js";
import { findUserById, updateUserProfile, updateSupplierProfile } from "../models/userModel.js";
import { logger } from "../utils/logger.js";

const MAX_AVATAR_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB
const ALLOWED_AVATAR_MIME_TYPES: Record<string, string> = {
    'image/jpeg': '.jpg',
    'image/jpg': '.jpg',
    'image/png': '.png',
};

export const getProfile = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        if (!userId) {
            return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });
        }

        const user = await findUserById(userId);
        if (!user) {
            return res.status(404).json({ status: 'error', message: 'User tidak ditemukan' });
        }

        return res.status(200).json({
            status: 'success',
            message: 'Profil berhasil diambil',
            data: user,
        });
    } catch (error: any) {
        logger.error('Error fetching user profile', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({ status: 'error', message: 'Gagal mengambil profile' });
    }
};

export const updateProfile = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        const role = req.user?.role;
        if (!userId) {
            return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });
        }

        const { full_name, address, company_name, description } = req.body;
        const userUpdatePayload: { full_name?: string; address?: string | null } = {};
        if (full_name !== undefined) userUpdatePayload.full_name = full_name;
        if (address !== undefined) userUpdatePayload.address = address;

        const updatedUser = await updateUserProfile(userId, userUpdatePayload);

        // Jika role supplier, otomatis sinkronkan company_name dengan full_name (jika company_name tidak dikirim eksplisit)
        let updatedSupplier = null;
        if (role === 'supplier') {
            const supplierUpdatePayload: { company_name?: string; description?: string } = {};
            const resolvedCompanyName = company_name ?? full_name;
            if (resolvedCompanyName !== undefined) {
                supplierUpdatePayload.company_name = resolvedCompanyName;
            }
            if (description !== undefined) {
                supplierUpdatePayload.description = description;
            }

            if (Object.keys(supplierUpdatePayload).length > 0) {
                updatedSupplier = await updateSupplierProfile(userId, supplierUpdatePayload);
            }
        }

        return res.status(200).json({
            status: 'success',
            message: 'Profil berhasil diperbarui',
            data: {
                user: updatedUser,
                supplier: updatedSupplier,
            },
        });
    } catch (error: any) {
        logger.error('Error updating user profile', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({
            status: 'error',
            message: 'Data gagal diperbarui',
        });
    }
};

export const uploadAvatar = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        if (!userId) {
            return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });
        }

        const { image_base64, mime_type } = req.body as {
            image_base64?: string;
            mime_type?: string;
            file_name?: string;
        };

        if (!image_base64 || typeof image_base64 !== 'string') {
            return res.status(400).json({ status: 'error', message: 'Data gambar wajib diisi' });
        }

        let detectedMime = (mime_type || '').trim().toLowerCase();
        let rawBase64 = image_base64.trim();

        const dataUriMatch = rawBase64.match(/^data:(image\/(?:jpeg|jpg|png));base64,(.+)$/i);
        if (dataUriMatch) {
            detectedMime = dataUriMatch[1]!.toLowerCase();
            rawBase64 = dataUriMatch[2]!;
        }

        const ext = ALLOWED_AVATAR_MIME_TYPES[detectedMime];
        if (!ext) {
            return res.status(400).json({
                status: 'error',
                message: 'Format foto tidak didukung. Gunakan JPG atau PNG.',
            });
        }

        const imageBuffer = Buffer.from(rawBase64, 'base64');
        if (imageBuffer.length === 0) {
            return res.status(400).json({ status: 'error', message: 'Data gambar tidak valid' });
        }

        if (imageBuffer.length > MAX_AVATAR_SIZE_BYTES) {
            return res.status(400).json({
                status: 'error',
                message: 'Ukuran foto melebihi batas maksimal 5 MB',
            });
        }

        const uploadDir = path.resolve('uploads', 'avatars');
        fs.mkdirSync(uploadDir, { recursive: true });

        const fileName = `${crypto.randomUUID()}${ext}`;
        const filePath = path.join(uploadDir, fileName);
        fs.writeFileSync(filePath, imageBuffer);

        const avatarUrl = `/uploads/avatars/${fileName}`;
        const updatedUser = await updateUserProfile(userId, { avatar_url: avatarUrl });
        const fullUrl = `${req.protocol}://${req.get('host')}${avatarUrl}`;

        return res.status(200).json({
            status: 'success',
            message: 'Foto profil berhasil diperbarui',
            data: {
                avatar_url: avatarUrl,
                full_url: fullUrl,
                user: updatedUser,
            },
        });
    } catch (error: any) {
        logger.error('Error uploading user avatar', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({
            status: 'error',
            message: 'Gagal mengunggah foto profil',
        });
    }
};
