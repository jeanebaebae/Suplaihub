import { Response } from "express";
import { AuthenticatedRequest } from "../middlewares/authMiddleware.js";
import { findUserById, updateUserProfile, updateSupplierProfile } from "../models/userModel.js";
import { logger } from "../utils/logger.js";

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
