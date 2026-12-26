
import { useState, useEffect } from "react";
import {
  CreditCard,
  Smartphone,
  Banknote,
  ShieldCheck,
  MapPin,
  CalendarDays,
  CarFront,
  Clock3,
  AlertCircle,
  CheckCircle2,
  LoaderCircle,
  ArrowRight,
  Wallet,
  LockKeyhole,
  Sparkles,
} from "lucide-react";

import SectionHeading from "../components/SectionHeading";
import api, { paymentAPI } from "../services/api";

const methods = [
  {
    id: "UPI",
    label: "UPI Payment",
    description: "Google Pay, PhonePe, Paytm",
    icon: Smartphone,
  },
  {
    id: "CARD",
    label: "Credit / Debit Card",
    description: "Visa, Mastercard and RuPay",
    icon: CreditCard,
  },
  {
    id: "CASH",
    label: "Cash Payment",
    description: "Pay at the parking counter",
    icon: Banknote,
  },
];

export default function Payment({
  bookingId,
  onBookingIdChange,
  onPaymentComplete,
}) {
  const [method, setMethod] = useState("UPI");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [payment, setPayment] = useState(null);

  const [bookingDetails, setBookingDetails] = useState(null);
const [bookingLoading, setBookingLoading] = useState(false);
const [bookingError, setBookingError] = useState("");

useEffect(() => {
  if (!bookingId || Number(bookingId) <= 0) {
    setBookingDetails(null);
    return;
  }

  let active = true;

  const fetchBooking = async () => {
    try {
      setBookingLoading(true);
      setBookingError("");
      setBookingDetails(null);

      const response = await api.get(`/api/bookings/${bookingId}`);

      if (active) {
        setBookingDetails(response.data);
      }
    } catch (err) {
      if (active) {
        setBookingError(
          err.response?.data?.message ||
            "Unable to load booking details."
        );
      }
    } finally {
      if (active) {
        setBookingLoading(false);
      }
    }
  };

  fetchBooking();

  return () => {
    active = false;
  };
}, [bookingId]);

const formatDate = (date) => {
  if (!date) return "—";

  return new Date(date).toLocaleDateString("en-IN", {
    day: "2-digit",
    month: "long",
    year: "numeric",
  });
};

const formatDuration = (start, end) => {
  if (!start || !end) return "—";

  const difference =
    new Date(end).getTime() - new Date(start).getTime();

  const totalMinutes = Math.floor(difference / 60000);

  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;

  if (hours === 0) return `${minutes} minutes`;

  return minutes > 0
    ? `${hours} hours ${minutes} minutes`
    : `${hours} hours`;
};

  const handlePayment = async () => {
    setError("");
    setPayment(null);

    if (!bookingId || Number(bookingId) <= 0) {
      setError("Please enter a valid booking ID.");
      return;
    }

    try {
      setLoading(true);

      const response = await paymentAPI.makePayment({
        bookingId: Number(bookingId),
        paymentMethod: method,
        simulateSuccess: true,
      });

      const data = response.data;
      setPayment(data);

      if (data.paymentStatus !== "SUCCESS") {
        setError(
          `Payment was not successful. Status: ${
            data.paymentStatus || "Unknown"
          }`
        );
        return;
      }

      onPaymentComplete(data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          err.response?.data?.error ||
          "Payment request failed. Please check your booking ID and try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-7">
      <SectionHeading
        eyebrow="STEP 01 · SECURE CHECKOUT"
        title="Complete your payment"
        description="Choose your preferred payment method and confirm your parking reservation."
      />

      {/* Payment introduction */}
      <div className="relative overflow-hidden rounded-3xl bg-gradient-to-r from-[#075B66] to-[#176B9A] p-7 text-white shadow-lg shadow-[#075B66]/15 sm:p-9">
        <div className="absolute -right-12 -top-16 h-48 w-48 rounded-full bg-white/10" />
        <div className="absolute -bottom-24 right-32 h-48 w-48 rounded-full bg-white/5" />

        <div className="relative z-10 flex items-center justify-between gap-5">
          <div>
            <div className="mb-4 inline-flex items-center gap-2 rounded-full border border-white/20 bg-white/10 px-3 py-1.5 text-xs font-semibold text-white/90">
              <Sparkles size={14} />
              SmartPark Plus
            </div>

            <h2 className="text-2xl font-bold tracking-tight sm:text-3xl">
              Park smarter. Pay easier.
            </h2>

            <p className="mt-2 max-w-md text-sm leading-6 text-white/75">
              Complete your parking payment and get your digital QR pass for
              a smooth parking experience.
            </p>
          </div>

          <div className="hidden h-20 w-20 shrink-0 items-center justify-center rounded-2xl border border-white/20 bg-white/10 sm:flex">
            <Wallet size={38} strokeWidth={1.5} />
          </div>
        </div>
      </div>

      <div className="grid items-start gap-6 lg:grid-cols-[1.45fr_0.85fr]">

        {/* Left section */}
        <div className="space-y-6">

          {/* Booking details */}
          <div className="rounded-2xl border border-[#D6E8ED] bg-white p-6 shadow-sm sm:p-7">
            <div className="mb-6 flex items-center gap-3">
              <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#DCEFF7] text-[#12618A]">
                <CalendarDays size={21} />
              </div>

              <div>
                <h2 className="font-bold text-[#123B4A]">
                  Booking information
                </h2>
                <p className="mt-1 text-xs text-[#526D78]">
                  Enter your reservation reference
                </p>
              </div>
            </div>

            <label className="mb-2 block text-sm font-semibold text-[#123B4A]">
              Booking ID
            </label>

            <input
              type="number"
              min="1"
              value={bookingId}
              onChange={(e) => {
                onBookingIdChange(e.target.value);
                setPayment(null);
                setError("");
              }}
              placeholder="Enter your booking ID"
              className="w-full rounded-xl border border-[#D6E8ED] bg-[#F8FCFD] px-4 py-3.5 text-sm text-[#123B4A] outline-none transition placeholder:text-[#94AAB2] focus:border-[#087E8B] focus:bg-white focus:ring-4 focus:ring-[#087E8B]/10"
            />

            <p className="mt-2 text-xs text-[#526D78]">
              Use the booking ID generated by the booking module.
            </p>

            <div className="my-6 border-t border-dashed border-[#D6E8ED]" />

            <div className="grid gap-5 sm:grid-cols-2">
  <DetailItem
    icon={MapPin}
    label="Parking location"
    value={
      bookingLoading
        ? "Loading..."
        : bookingDetails?.parkingSlot?.parkingZone
            ?.parkingFloor?.parkingLocation?.locationName || "—"
    }
  />

  <DetailItem
    icon={CarFront}
    label="Vehicle"
    value={
      bookingLoading
        ? "Loading..."
        : bookingDetails?.vehicle
          ? `${bookingDetails.vehicle.brand} ${bookingDetails.vehicle.model}`
          : "—"
    }
  />

  <DetailItem
    icon={CalendarDays}
    label="Parking date"
    value={
      bookingLoading
        ? "Loading..."
        : formatDate(bookingDetails?.startTime)
    }
  />

  <DetailItem
    icon={Clock3}
    label="Duration"
    value={
      bookingLoading
        ? "Loading..."
        : formatDuration(
            bookingDetails?.startTime,
            bookingDetails?.endTime
          )
    }
  />
</div>{bookingError && (
  <div className="mt-5 rounded-lg border border-red-100 bg-red-50 p-3 text-xs text-red-700">
    {bookingError}
  </div>
)}

{bookingDetails && (
  <div className="mt-5 rounded-lg bg-[#F0F8FA] p-3 text-xs text-[#526D78]">
    <CheckCircle2 size={15} className="mr-2 inline text-[#087E8B]" />
    Booking details loaded successfully.
    <p className="mt-1">
      Slot: {bookingDetails.parkingSlot?.slotNumber || "—"}
    </p>
  </div>
)}
          </div>

          {/* Payment methods */}
          <div className="rounded-2xl border border-[#D6E8ED] bg-white p-6 shadow-sm sm:p-7">
            <div className="mb-6">
              <h2 className="font-bold text-[#123B4A]">
                Choose payment method
              </h2>
              <p className="mt-1 text-sm text-[#526D78]">
                Select how you would like to pay.
              </p>
            </div>

            <div className="space-y-3">
              {methods.map((item) => {
                const Icon = item.icon;
                const selected = method === item.id;

                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => setMethod(item.id)}
                    className={`group flex w-full items-center gap-4 rounded-xl border p-4 text-left transition-all duration-200 ${
                      selected
                        ? "border-[#087E8B] bg-[#F0F8FA] shadow-sm shadow-[#087E8B]/10"
                        : "border-[#D6E8ED] bg-white hover:border-[#087E8B]/50 hover:bg-[#F8FCFD]"
                    }`}
                  >
                    <div
                      className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-xl transition ${
                        selected
                          ? "bg-[#087E8B] text-white shadow-md shadow-[#087E8B]/20"
                          : "bg-[#E0EDF5] text-[#176B9A]"
                      }`}
                    >
                      <Icon size={22} />
                    </div>

                    <div className="min-w-0 flex-1">
                      <p className="text-sm font-bold text-[#123B4A]">
                        {item.label}
                      </p>
                      <p className="mt-1 text-xs text-[#526D78]">
                        {item.description}
                      </p>
                    </div>

                    <div
                      className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full border-2 transition ${
                        selected
                          ? "border-[#087E8B] bg-[#087E8B]"
                          : "border-[#B7CDD4] bg-white"
                      }`}
                    >
                      {selected && (
                        <CheckCircle2 size={13} className="text-white" />
                      )}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        </div>

        {/* Right section */}
        <div className="space-y-5 lg:sticky lg:top-6">

          {/* Summary card */}
          <div className="overflow-hidden rounded-2xl border border-[#D6E8ED] bg-white shadow-sm">
            <div className="bg-gradient-to-r from-[#075B66] to-[#176B9A] p-6 text-white">
              <div className="flex items-center gap-2 text-white/80">
                <Wallet size={18} />
                <span className="text-sm font-medium">
                  Payment summary
                </span>
              </div>

              <p className="mt-4 text-sm text-white/70">
                Total payable amount
              </p>

            <h2 className="mt-1 text-4xl font-bold">
  {bookingDetails?.totalAmount != null
    ? `₹${bookingDetails.totalAmount}`
    : "₹--"}
</h2>
              <p className="mt-2 text-xs text-white/70">
                Amount calculated by the backend
              </p>
            </div>

            <div className="space-y-4 p-6">
              <div className="flex justify-between gap-3 text-sm">
                <span className="text-[#526D78]">Booking ID</span>
                <span className="font-semibold text-[#123B4A]">
                  {bookingId || "--"}
                </span>
              </div>

              <div className="flex justify-between gap-3 text-sm">
                <span className="text-[#526D78]">Payment method</span>
                <span className="font-semibold text-[#123B4A]">
                  {method}
                </span>
              </div>

              <div className="border-t border-dashed border-[#D6E8ED]" />

              <div className="flex justify-between gap-3 text-sm">
                <span className="text-[#526D78]">Payment status</span>
                <span
                  className={`font-bold ${
                    payment?.paymentStatus === "SUCCESS"
                      ? "text-[#08765D]"
                      : "text-[#526D78]"
                  }`}
                >
                  {payment?.paymentStatus || "Awaiting payment"}
                </span>
              </div>

              {payment && (
                <div className="rounded-xl bg-[#D8F0E8] p-4">
                  <div className="flex items-center gap-2 text-[#08765D]">
                    <CheckCircle2 size={18} />
                    <span className="text-sm font-bold">
                      Payment successful
                    </span>
                  </div>
                  <p className="mt-2 break-all text-xs text-[#526D78]">
                    Transaction: {payment.transactionReference}
                  </p>
                </div>
              )}

              <div className="rounded-xl border border-[#D6E8ED] bg-[#F0F8FA] p-4">
                <div className="flex items-start gap-3">
                  <div className="rounded-lg bg-white p-2 text-[#087E8B]">
                    <ShieldCheck size={20} />
                  </div>
                  <div>
                    <p className="text-sm font-bold text-[#123B4A]">
                      Secure mock payment
                    </p>
                    <p className="mt-1 text-xs leading-5 text-[#526D78]">
                      This is a simulated transaction through your backend.
                      No real bank account is charged.
                    </p>
                  </div>
                </div>
              </div>

              {error && (
                <div className="flex items-start gap-2 rounded-xl border border-red-100 bg-red-50 p-4 text-sm text-red-700">
                  <AlertCircle size={18} className="mt-0.5 shrink-0" />
                  <p>{error}</p>
                </div>
              )}

              <button
                type="button"
                onClick={handlePayment}
                disabled={loading}
                className="flex w-full items-center justify-center gap-2 rounded-xl bg-[#087E8B] px-5 py-4 text-sm font-bold text-white shadow-md shadow-[#087E8B]/15 transition-all duration-200 hover:-translate-y-0.5 hover:bg-[#066B75] hover:shadow-lg disabled:cursor-not-allowed disabled:opacity-60 disabled:hover:translate-y-0"
              >
                {loading ? (
                  <LoaderCircle size={19} className="animate-spin" />
                ) : (
                  <LockKeyhole size={18} />
                )}

                {loading ? "Processing payment..." : "Pay and continue"}

                {!loading && <ArrowRight size={18} />}
              </button>

              <p className="flex items-center justify-center gap-1.5 text-center text-xs text-[#526D78]">
                <ShieldCheck size={14} />
                Safe and secure checkout
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

function DetailItem({ icon: Icon, label, value }) {
  return (
    <div className="flex items-start gap-3">
      <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#DDF3F0] text-[#087E8B]">
        <Icon size={19} />
      </div>

      <div className="min-w-0">
        <p className="text-xs text-[#526D78]">{label}</p>
        <p className="mt-1 text-sm font-semibold text-[#123B4A]">
          {value}
        </p>
      </div>
    </div>
  );
}
