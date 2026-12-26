
import { useState } from "react";
import {
  QrCode,
  MapPin,
  CarFront,
  Clock3,
  ShieldCheck,
  Copy,
  TicketCheck,
  LoaderCircle,
  AlertCircle,
  CheckCircle2,
  CalendarDays,
  ArrowUpRight,
  Layers,
  ParkingCircle,
  IndianRupee,
} from "lucide-react";

import SectionHeading from "../components/SectionHeading";
import { qrAPI } from "../services/api";

export default function QRPass({
  bookingId,
  payment,
  bookingDetails,
  qrPass,
  onQrGenerated,
}) {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [copied, setCopied] = useState(false);

  const booking = bookingDetails;
  const slot = booking?.parkingSlot;
  const zone = slot?.parkingZone;
  const floor = zone?.parkingFloor;
  const location = floor?.parkingLocation;
  const vehicle = booking?.vehicle;

  const formatDate = (date) => {
    if (!date) return "—";

    return new Date(date).toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "long",
      year: "numeric",
    });
  };

  const formatTime = (date) => {
    if (!date) return "—";

    return new Date(date).toLocaleTimeString("en-IN", {
      hour: "2-digit",
      minute: "2-digit",
      hour12: true,
    });
  };

  const generatePass = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await qrAPI.generate(Number(bookingId));
      onQrGenerated(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          err.response?.data?.error ||
          "Unable to generate QR pass. Please check your booking and payment."
      );
    } finally {
      setLoading(false);
    }
  };

  const copyToken = async () => {
    if (!qrPass?.qrToken) return;

    try {
      await navigator.clipboard.writeText(qrPass.qrToken);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch {
      setError("Unable to copy QR token.");
    }
  };

  const qrImage = qrPass?.qrImage
    ? qrPass.qrImage.startsWith("data:") ||
      qrPass.qrImage.startsWith("http")
      ? qrPass.qrImage
      : `data:image/png;base64,${qrPass.qrImage}`
    : null;

  return (
    <div className="space-y-7">
      <SectionHeading
        eyebrow="STEP 02 · DIGITAL PARKING PASS"
        title="Your parking pass"
        description="Your reservation is ready. Generate your QR pass for a smooth parking entry."
      />

      {/* Booking confirmation */}
      <div className="flex flex-col gap-4 rounded-2xl border border-[#BFE5D8] bg-[#D8F0E8] p-5 sm:flex-row sm:items-center">
        <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-white text-[#08765D]">
          <CheckCircle2 size={25} />
        </div>

        <div className="flex-1">
          <p className="font-bold text-[#08765D]">
            Booking confirmed successfully
          </p>
          <p className="mt-1 text-sm text-[#526D78]">
            Your parking reservation is confirmed. Generate your digital pass below.
          </p>
        </div>

        <div className="rounded-lg bg-white px-4 py-2 text-xs font-bold text-[#08765D]">
          {booking?.bookingStatus || "CONFIRMED"}
        </div>
      </div>

      {/* Parking pass */}
      <div className="mx-auto max-w-5xl overflow-hidden rounded-3xl border border-[#D6E8ED] bg-white shadow-sm">

        {/* Header */}
        <div className="relative overflow-hidden bg-gradient-to-r from-[#075B66] to-[#176B9A] px-6 py-7 text-white sm:px-9 sm:py-8">
          <div className="absolute -right-12 -top-16 h-48 w-48 rounded-full bg-white/10" />
          <div className="absolute -bottom-20 right-36 h-40 w-40 rounded-full bg-white/5" />

          <div className="relative z-10 flex flex-col justify-between gap-5 sm:flex-row sm:items-center">
            <div>
              <div className="mb-4 inline-flex items-center gap-2 rounded-full border border-white/20 bg-white/10 px-3 py-1.5 text-xs font-semibold">
                <TicketCheck size={15} />
                SMARTPARK PLUS
              </div>

              <h2 className="text-2xl font-bold sm:text-3xl">
                Digital Parking Pass
              </h2>

              <p className="mt-2 text-sm text-white/75">
                Keep your QR code ready when you arrive.
              </p>
            </div>

            <div className="flex h-16 w-16 items-center justify-center rounded-2xl border border-white/20 bg-white/10">
              <QrCode size={34} />
            </div>
          </div>
        </div>

        <div className="grid md:grid-cols-[1.15fr_0.85fr]">

          {/* Booking information */}
          <div className="p-6 sm:p-9">
            <div className="flex items-center justify-between gap-3">
              <div>
                <p className="text-xs font-semibold uppercase tracking-wider text-[#526D78]">
                  Booking reference
                </p>

                <h3 className="mt-2 break-all text-2xl font-bold text-[#123B4A]">
                  {booking?.bookingReference || `#${bookingId || "—"}`}
                </h3>
              </div>

              <div className="rounded-xl bg-[#DDF3F0] p-3 text-[#087E8B]">
                <TicketCheck size={25} />
              </div>
            </div>

            <div className="my-7 border-t border-dashed border-[#D6E8ED]" />

            <h3 className="mb-5 text-sm font-bold text-[#123B4A]">
              Reservation details
            </h3>

            <div className="grid gap-6 sm:grid-cols-2">
              <PassDetail
                icon={MapPin}
                label="Parking location"
                value={location?.locationName || "—"}
              />

              <PassDetail
                icon={Layers}
                label="Floor and zone"
                value={
                  floor
                    ? `${floor.floorName} · ${zone?.zoneName || "—"}`
                    : "—"
                }
              />

              <PassDetail
                icon={ParkingCircle}
                label="Parking slot"
                value={slot?.slotNumber || "—"}
              />

              <PassDetail
                icon={CarFront}
                label="Vehicle"
                value={
                  vehicle
                    ? `${vehicle.brand} ${vehicle.model}`
                    : "—"
                }
              />

              <PassDetail
                icon={CarFront}
                label="Vehicle number"
                value={vehicle?.vehicleNumber || "—"}
              />

              <PassDetail
                icon={CalendarDays}
                label="Booking date"
                value={formatDate(booking?.startTime)}
              />

              <PassDetail
                icon={Clock3}
                label="Parking time"
                value={
                  booking?.startTime && booking?.endTime
                    ? `${formatTime(booking.startTime)} - ${formatTime(booking.endTime)}`
                    : "—"
                }
              />

              <PassDetail
                icon={IndianRupee}
                label="Parking amount"
                value={
                  booking?.totalAmount != null
                    ? `₹${booking.totalAmount}`
                    : "—"
                }
              />

              <PassDetail
                icon={TicketCheck}
                label="Payment ID"
                value={payment?.paymentId ?? "—"}
              />

              <PassDetail
                icon={Clock3}
                label="QR expiry"
                value={
                  qrPass?.expiryTime
                    ? new Date(qrPass.expiryTime).toLocaleString("en-IN")
                    : "Not generated"
                }
              />
            </div>

            {/* Address */}
            <div className="mt-7 rounded-xl border border-[#D6E8ED] bg-[#F0F8FA] p-4">
              <p className="text-xs font-semibold uppercase tracking-wider text-[#526D78]">
                Parking address
              </p>
              <p className="mt-2 flex items-start gap-2 text-sm font-semibold text-[#123B4A]">
                <MapPin size={17} className="mt-0.5 shrink-0 text-[#087E8B]" />
                {location?.address || "Address not available"}
              </p>
            </div>

            {/* QR token */}
            {qrPass?.qrToken && (
              <div className="mt-7 rounded-xl border border-[#D6E8ED] bg-[#F0F8FA] p-4">
                <div className="flex items-center justify-between gap-3">
                  <p className="text-xs font-semibold text-[#526D78]">
                    YOUR QR TOKEN
                  </p>

                  <button
                    type="button"
                    onClick={copyToken}
                    className="flex items-center gap-1.5 rounded-lg px-2 py-1 text-xs font-bold text-[#087E8B] transition hover:bg-white"
                  >
                    <Copy size={14} />
                    {copied ? "Copied!" : "Copy"}
                  </button>
                </div>

                <p className="mt-2 break-all font-mono text-xs text-[#123B4A]">
                  {qrPass.qrToken}
                </p>
              </div>
            )}
          </div>

          {/* QR code */}
          <div className="flex flex-col items-center justify-center border-t border-[#D6E8ED] bg-[#F0F8FA] p-6 text-center sm:p-9 md:border-l md:border-t-0">
            <div className="mb-5 flex items-center gap-2 text-sm font-bold text-[#123B4A]">
              <QrCode size={19} className="text-[#087E8B]" />
              Your parking QR code
            </div>

            <div className="flex h-64 w-64 max-w-full items-center justify-center rounded-2xl border border-[#D6E8ED] bg-white p-4 shadow-sm">
              {qrImage ? (
                <img
                  src={qrImage}
                  alt="SmartPark parking QR code"
                  className="h-full w-full object-contain"
                />
              ) : (
                <div className="flex flex-col items-center gap-3 text-[#B7CDD4]">
                  <QrCode size={125} strokeWidth={1.2} />
                  <span className="text-xs font-medium text-[#94AAB2]">
                    QR preview
                  </span>
                </div>
              )}
            </div>

            <div className="mt-5">
              <div
                className={`inline-flex items-center gap-2 rounded-full px-4 py-2 text-xs font-bold ${
                  qrPass
                    ? "bg-[#D8F0E8] text-[#08765D]"
                    : "bg-[#DCEFF7] text-[#176B9A]"
                }`}
              >
                {qrPass ? (
                  <CheckCircle2 size={15} />
                ) : (
                  <QrCode size={15} />
                )}

                {qrPass
                  ? qrPass.qrStatus || "QR GENERATED"
                  : "AWAITING GENERATION"}
              </div>

              <p className="mx-auto mt-3 max-w-xs text-xs leading-5 text-[#526D78]">
                {qrPass
                  ? "Your QR pass is ready. Present it at the parking entrance."
                  : "Generate your unique QR pass to access the parking facility."}
              </p>
            </div>

            <button
              type="button"
              onClick={generatePass}
              disabled={loading || Boolean(qrPass) || !bookingId}
              className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-[#087E8B] px-5 py-4 text-sm font-bold text-white shadow-md shadow-[#087E8B]/15 transition hover:-translate-y-0.5 hover:bg-[#066B75] disabled:cursor-not-allowed disabled:opacity-60 disabled:hover:translate-y-0"
            >
              {loading ? (
                <LoaderCircle size={19} className="animate-spin" />
              ) : qrPass ? (
                <CheckCircle2 size={19} />
              ) : (
                <QrCode size={19} />
              )}

              {loading
                ? "Generating pass..."
                : qrPass
                  ? "QR pass generated"
                  : "Generate QR pass"}

              {!loading && !qrPass && <ArrowUpRight size={18} />}
            </button>
          </div>
        </div>

        {/* Error */}
        {error && (
          <div className="mx-6 mb-6 flex items-start gap-3 rounded-xl border border-red-100 bg-red-50 p-4 text-sm text-red-700 sm:mx-9">
            <AlertCircle size={19} className="mt-0.5 shrink-0" />
            <p>{error}</p>
          </div>
        )}

        {/* Footer */}
        <div className="border-t border-[#D6E8ED] bg-white px-6 py-5 sm:px-9">
          <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div className="flex items-center gap-2 text-xs text-[#526D78]">
              <ShieldCheck size={18} className="shrink-0 text-[#087E8B]" />
              Your parking pass is securely generated by SmartPark Plus.
            </div>

            <span className="text-xs font-semibold text-[#087E8B]">
              Smart parking made simple
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}

function PassDetail({ icon: Icon, label, value }) {
  return (
    <div className="flex min-w-0 items-start gap-3">
      <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#DDF3F0] text-[#087E8B]">
        <Icon size={19} />
      </div>

      <div className="min-w-0">
        <p className="text-xs text-[#526D78]">{label}</p>
        <p className="mt-1 break-words text-sm font-semibold text-[#123B4A]">
          {value}
        </p>
      </div>
    </div>
  );
}
