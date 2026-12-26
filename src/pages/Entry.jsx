
import { useState } from "react";
import {
  ScanLine,
  QrCode,
  ShieldCheck,
  CarFront,
  MapPin,
  Clock3,
  CircleCheck,
  AlertCircle,
  LoaderCircle,
  ArrowRight,
} from "lucide-react";

import SectionHeading from "../components/SectionHeading";
import { qrAPI, sessionAPI } from "../services/api";

export default function Entry({ qrPass, onEntryComplete }) {
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState("idle");
  const [message, setMessage] = useState("");

  const handleEntry = async () => {
    if (!qrPass?.qrToken) {
      setStatus("error");
      setMessage("QR pass is not available. Please generate your QR pass first.");
      return;
    }

    try {
      setLoading(true);
      setStatus("idle");
      setMessage("");

      await qrAPI.validate(qrPass.qrToken);

      const response = await sessionAPI.entry(qrPass.qrToken);

      setStatus("success");
      setMessage("Entry verified successfully. Your parking session has started.");

      onEntryComplete(response.data);
    } catch (error) {
      setStatus("error");
      setMessage(
        error.response?.data?.message ||
          "Unable to verify entry. Please check your QR pass and try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-8">
      <SectionHeading
        title="Parking Entry"
        subtitle="Scan and verify your QR pass to enter the parking area."
      />

      <div className="grid gap-6 lg:grid-cols-2">
        {/* QR Verification Card */}
        <div className="overflow-hidden rounded-3xl border border-[#D6E8ED] bg-white shadow-sm">
          <div className="bg-gradient-to-r from-[#075B66] to-[#176B9A] px-6 py-6 text-white">
            <div className="flex items-center gap-3">
              <div className="rounded-xl bg-white/15 p-3">
                <ScanLine size={25} />
              </div>
              <div>
                <h3 className="text-lg font-bold">QR Verification</h3>
                <p className="mt-1 text-sm text-white/75">
                  Parking entry authorization
                </p>
              </div>
            </div>
          </div>

          <div className="p-6 sm:p-8">
            <div className="mx-auto flex max-w-xs flex-col items-center rounded-2xl border-2 border-dashed border-[#D6E8ED] bg-[#F0F8FA] px-6 py-9 text-center">
              <div className="mb-4 flex min-h-[180px] min-w-[180px] items-center justify-center rounded-2xl bg-white p-4 shadow-sm">
  {qrPass?.qrImage ? (
   <img
  src={`data:image/png;base64,${qrPass.qrImage}`}
  alt="Parking QR Code"
  className="h-40 w-40 object-contain"
/>
  ) : (
    <div className="text-center">
      <QrCode
        size={76}
        strokeWidth={1.5}
        className="mx-auto text-[#087E8B]"
      />
      <p className="mt-2 text-xs text-[#526D78]">
        QR image not available
      </p>
    </div>
  )}
</div>

              <p className="font-semibold text-[#123B4A]">
                QR Pass Ready
              </p>
              <p className="mt-2 break-all text-xs text-[#526D78]">
                {qrPass?.qrToken || "No QR token available"}
              </p>
            </div>

            <button
              type="button"
              onClick={handleEntry}
              disabled={loading || status === "success"}
              className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-[#075B66] to-[#176B9A] px-5 py-4 text-sm font-bold text-white shadow-md transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {loading ? (
                <>
                  <LoaderCircle size={19} className="animate-spin" />
                  Verifying QR Pass...
                </>
              ) : status === "success" ? (
                <>
                  <CircleCheck size={19} />
                  Entry Verified
                </>
              ) : (
                <>
                  <ScanLine size={19} />
                  Verify & Allow Entry
                  <ArrowRight size={18} />
                </>
              )}
            </button>
          </div>
        </div>

        {/* Entry Information */}
        <div className="space-y-5">
          <div className="rounded-3xl border border-[#D6E8ED] bg-white p-6 shadow-sm sm:p-7">
            <div className="mb-5 flex items-center gap-3">
              <div className="rounded-xl bg-[#DCEFF7] p-3 text-[#176B9A]">
                <CarFront size={23} />
              </div>
              <div>
                <h3 className="font-bold text-[#123B4A]">
                  Entry Information
                </h3>
                <p className="text-sm text-[#526D78]">
                  Your parking access details
                </p>
              </div>
            </div>

            <div className="space-y-4">
              <div className="flex items-center justify-between gap-3 border-b border-[#D6E8ED] pb-4">
                <span className="text-sm text-[#526D78]">Booking ID</span>
                <span className="text-sm font-bold text-[#123B4A]">
                  {qrPass?.bookingId || "—"}
                </span>
              </div>

              <div className="flex items-center justify-between gap-3 border-b border-[#D6E8ED] pb-4">
                <span className="text-sm text-[#526D78]">QR Status</span>
                <span className="rounded-full bg-[#D8F0E8] px-3 py-1 text-xs font-bold text-[#08765D]">
                  {qrPass?.qrStatus || "GENERATED"}
                </span>
              </div>

              <div className="flex items-center justify-between gap-3">
                <span className="text-sm text-[#526D78]">Pass Expiry</span>
                <span className="text-right text-sm font-semibold text-[#123B4A]">
                  {qrPass?.expiryTime
                    ? new Date(qrPass.expiryTime).toLocaleString()
                    : "—"}
                </span>
              </div>
            </div>
          </div>

          <div className="rounded-2xl border border-[#D6E8ED] bg-[#DDF3F0] p-5">
            <div className="flex items-start gap-3">
              <ShieldCheck
                size={23}
                className="mt-0.5 shrink-0 text-[#087E8B]"
              />
              <div>
                <h4 className="font-bold text-[#123B4A]">
                  Secure Parking Access
                </h4>
                <p className="mt-1 text-sm leading-6 text-[#526D78]">
                  Your QR pass is used to verify your booking before entry.
                  Keep your pass ready for verification.
                </p>
              </div>
            </div>
          </div>

          <div className="rounded-2xl border border-[#D6E8ED] bg-white p-5">
            <div className="flex items-center gap-3">
              <MapPin size={20} className="text-[#087E8B]" />
              <div>
                <p className="text-sm font-semibold text-[#123B4A]">
                  Parking Entry Gate
                </p>
                <p className="text-xs text-[#526D78]">
                  Present your QR pass at the entry point.
                </p>
              </div>
            </div>
            <div className="mt-4 flex items-center gap-3">
              <Clock3 size={20} className="text-[#087E8B]" />
              <p className="text-sm text-[#526D78]">
                Entry will be recorded when verification succeeds.
              </p>
            </div>
          </div>
        </div>
      </div>

      {/* Verification Result */}
      {status !== "idle" && (
        <div
          className={`flex items-start gap-3 rounded-2xl border p-5 ${
            status === "success"
              ? "border-[#B9E4D3] bg-[#D8F0E8]"
              : "border-red-200 bg-red-50"
          }`}
        >
          {status === "success" ? (
            <CircleCheck className="mt-0.5 shrink-0 text-[#08765D]" size={22} />
          ) : (
            <AlertCircle className="mt-0.5 shrink-0 text-red-600" size={22} />
          )}

          <div>
            <p
              className={`font-bold ${
                status === "success" ? "text-[#08765D]" : "text-red-700"
              }`}
            >
              {status === "success" ? "Entry Successful" : "Verification Failed"}
            </p>
            <p
              className={`mt-1 text-sm ${
                status === "success" ? "text-[#08765D]" : "text-red-600"
              }`}
            >
              {message}
            </p>
          </div>
        </div>
      )}
    </div>
  );
}
