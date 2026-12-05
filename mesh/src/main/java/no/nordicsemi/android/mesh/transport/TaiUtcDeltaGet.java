package no.nordicsemi.android.mesh.transport;

import no.nordicsemi.android.mesh.logger.MeshLogger;

import androidx.annotation.NonNull;

import no.nordicsemi.android.mesh.ApplicationKey;
import no.nordicsemi.android.mesh.opcodes.ApplicationMessageOpCodes;
import no.nordicsemi.android.mesh.utils.SecureUtils;

/**
 * To be used as a wrapper class when creating a TaiUtcDeltaGet message.
 */
public class TaiUtcDeltaGet extends ApplicationMessage {

    private static final String TAG = TaiUtcDeltaGet.class.getSimpleName();
    private static final int OP_CODE = ApplicationMessageOpCodes.TAI_UTC_DELTA_GET;

    /**
     * Constructs TaiUtcDeltaGet message.
     *
     * @param appKey application key for this message
     * @throws IllegalArgumentException if any illegal arguments are passed
     */
    public TaiUtcDeltaGet(@NonNull final ApplicationKey appKey) throws IllegalArgumentException {
        super(appKey);
        assembleMessageParameters();
    }

    @Override
    public int getOpCode() {
        return OP_CODE;
    }

    @Override
    void assembleMessageParameters() {
        MeshLogger.verbose(TAG, "Creating message");
        mAid = SecureUtils.calculateK4(mAppKey.getKey());
    }
}
