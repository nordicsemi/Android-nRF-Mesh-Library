package no.nordicsemi.android.mesh.transport;

import no.nordicsemi.android.mesh.logger.MeshLogger;

import androidx.annotation.NonNull;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import no.nordicsemi.android.mesh.ApplicationKey;
import no.nordicsemi.android.mesh.opcodes.ApplicationMessageOpCodes;
import no.nordicsemi.android.mesh.utils.SecureUtils;

/**
 * To be used as a wrapper class for when creating the TaiUtcDeltaSet message.
 */
public final class TaiUtcDeltaSet extends ApplicationMessage {
    private static final String TAG = TaiUtcDeltaSet.class.getSimpleName();
    private static final int OP_CODE = ApplicationMessageOpCodes.TAI_UTC_DELTA_SET;
    private static final int TAI_UTC_DELTA_SET_LENGTH = 9;
    private static final short TAI_UTC_DELTA_ZERO = 0x00FF;
    private short newTaiUtcDelta;
    private long timeOfChange;

    /**
     * Constructs TimeZoneSet message.
     *
     * @param appKey         {@link ApplicationKey} key for this message
     * @param newTaiUtcDelta new TAI-UTC delta in seconds
     * @param timeOfChange   point in time (TAI seconds) for change
     */
    public TaiUtcDeltaSet(
            @NonNull final ApplicationKey appKey,
            @NonNull final short newTaiUtcDelta,
            @NonNull final long timeOfChange) {
        super(appKey);
        if (newTaiUtcDelta < -255 || newTaiUtcDelta > 32512 ) {
            throw new IllegalArgumentException("TAI-UTC Delta value must be between -255 to 32512");
        }
        this.newTaiUtcDelta = newTaiUtcDelta;
        this.timeOfChange = timeOfChange;
        assembleMessageParameters();
    }

    @Override
    void assembleMessageParameters() {
        mAid = SecureUtils.calculateK4(mAppKey.getKey());
        final ByteBuffer buffer = ByteBuffer.allocate(TAI_UTC_DELTA_SET_LENGTH).order(ByteOrder.LITTLE_ENDIAN);
        MeshLogger.verbose(TAG, "Creating message");
        MeshLogger.verbose(TAG, "tai-utc-delta: " + newTaiUtcDelta);
        MeshLogger.verbose(TAG, "time of change:" + timeOfChange);
        buffer.putShort((short) (newTaiUtcDelta + TAI_UTC_DELTA_ZERO));
        buffer.putInt((int) timeOfChange);
        buffer.put((byte) (timeOfChange >> 32));
        mParameters = buffer.array();
    }

    @Override
    public int getOpCode() {
        return OP_CODE;
    }

    /**
     * Returns the New TAI-UTC Delta
     *
     * @return TAI-UTC delta in seconds
     */
    @NonNull
    public short getNewTaiUtcDelta() {
        return newTaiUtcDelta;
    }

    /**
     * Returns the point in time (using the TAI Seconds format) when the New Time Zone Offset shall be applied.
     *
     * @return TAI in seconds
     */
    public long getTimeOfChange() {
        return timeOfChange;
    }
}
