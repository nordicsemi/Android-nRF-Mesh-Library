package no.nordicsemi.android.mesh.transport;

import android.os.Parcel;
import android.os.Parcelable;
import no.nordicsemi.android.mesh.logger.MeshLogger;

import androidx.annotation.NonNull;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import no.nordicsemi.android.mesh.data.TimeZoneOffset;
import no.nordicsemi.android.mesh.opcodes.ApplicationMessageOpCodes;
import no.nordicsemi.android.mesh.utils.MeshAddress;

/**
 * To be used as a wrapper class for when creating the TimeZoneStatus Message.
 */
public final class TaiUtcDeltaStatus extends ApplicationStatusMessage implements Parcelable {
    private static final String TAG = TaiUtcDeltaStatus.class.getSimpleName();
    private static final int OP_CODE = ApplicationMessageOpCodes.TAI_UTC_DELTA_STATUS;
    private static final int TAI_UTC_DELTA_STATUS_LENGTH = 9;
    private static final short TAI_UTC_DELTA_ZERO = 0x00FF;
    private short currentTaiUtcDelta = 0;
    private short newTaiUtcDelta = 0;
    private long timeOfChange = 0x0;

    private static final Parcelable.Creator<TaiUtcDeltaStatus> CREATOR = new Parcelable.Creator<TaiUtcDeltaStatus>() {
        @Override
        public TaiUtcDeltaStatus createFromParcel(Parcel in) {
            final AccessMessage message = in.readParcelable(AccessMessage.class.getClassLoader());
            return new TaiUtcDeltaStatus(message);
        }

        @Override
        public TaiUtcDeltaStatus[] newArray(int size) {
            return new TaiUtcDeltaStatus[size];
        }
    };

    /**
     * Constructs the TimeZoneStatus message.
     *
     * @param message Access Message
     */
    public TaiUtcDeltaStatus(@NonNull final AccessMessage message) {
        super(message);
        this.mParameters = message.getParameters();
        parseStatusParameters();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        final AccessMessage message = (AccessMessage) mMessage;
        dest.writeParcelable(message, flags);
    }

    @Override
    void parseStatusParameters() {
        MeshLogger.verbose(TAG, "Received TAI-UTC Delta status from: " + MeshAddress.formatAddress(mMessage.getSrc(), true));
        if (mParameters.length == TAI_UTC_DELTA_STATUS_LENGTH) {
            final ByteBuffer buffer = ByteBuffer.wrap(mParameters).order(ByteOrder.LITTLE_ENDIAN);
            currentTaiUtcDelta = (short) (buffer.getShort() - TAI_UTC_DELTA_ZERO);
            newTaiUtcDelta = (short) (buffer.getShort() - TAI_UTC_DELTA_ZERO);
            timeOfChange = ((long) buffer.getInt() & 0xFFFFFFFFL) | (((long) buffer.get() & 0xFF) << 32);
            MeshLogger.verbose(TAG, "current " + currentTaiUtcDelta);
            MeshLogger.verbose(TAG, "new " + newTaiUtcDelta);
            MeshLogger.verbose(TAG, "time of change: " + timeOfChange);
        }
    }

    @Override
    public int getOpCode() {
        return OP_CODE;
    }

    /**
     * Returns the Current TAI-UTC delta in seconds
     *
     * @return the current TAI-UTC delta
     */
    @NonNull
    public short getCurrentTaiUtcDelta() {
        return currentTaiUtcDelta;
    }

    /**
     * Returns the New TAI-UTC delta in seconds
     *
     * @return the new TAI-UTC delta
     */
    @NonNull
    public short getNewTaiUtcDelta() {
        return newTaiUtcDelta;
    }

    /**
     * Returns the point in time (using the TAI Seconds format) when the New TAI-UTC delta shall be applied.
     *
     * @return TAI in seconds
     */
    public long getTimeOfChange() {
        return timeOfChange;
    }
}
