import { useState } from "react";
import { CheckCircle2, RotateCcw } from "lucide-react";

import StepProgress from "./components/StepProgress";
import StepNavigation from "./components/StepNavigation";

import Payment from "./pages/Payment";
import QRPass from "./pages/QRPass";
import Entry from "./pages/Entry";
import Exit from "./pages/Exit";
import Receipt from "./pages/Receipt";
import api from "./services/api";

const TOTAL_STEPS = 5;

function App({ initialBookingId = "" }) {
  const [currentStep, setCurrentStep] = useState(0);
  const [bookingId, setBookingId] = useState(String(initialBookingId));
  const [payment, setPayment] = useState(null);
  const [qrPass, setQrPass] = useState(null);
  const [session, setSession] = useState(null);
  const [exitData, setExitData] = useState(null);
  const [bookingDetails, setBookingDetails] = useState(null);

const handlePaymentComplete = async (data) => {
  setPayment(data);
  setQrPass(null);
  setSession(null);
  setExitData(null);
  setBookingDetails(null);

  try {
    const response = await api.get(`/api/bookings/${bookingId}`);

    setBookingDetails(response.data);
    setCurrentStep(1);
  } catch (error) {
    console.error("Failed to fetch booking details:", error);
    alert("Unable to load booking details. Please check your login and try again.");
  }
};

  const handleQrGenerated = (data) => {
    setQrPass(data);
  };

  const handleEntryComplete = (data) => {
    setSession(data);
  };

  const handleExitComplete = (data) => {
    setExitData(data);
  };

  const handleNext = () => {
    setCurrentStep((previous) => Math.min(previous + 1, TOTAL_STEPS - 1));
  };

  const handleBack = () => {
    setCurrentStep((previous) => Math.max(previous - 1, 0));
  };

  const handleFinish = () => {
    setCurrentStep(0);
    setBookingId(String(initialBookingId));
    setPayment(null);
    setQrPass(null);
    setSession(null);
    setExitData(null);
  };

  const canContinue = [
    Boolean(payment),
    Boolean(qrPass),
    Boolean(session),
    Boolean(exitData),
    true,
  ][currentStep];

  const renderPage = () => {
    switch (currentStep) {
      case 0:
        return (
          <Payment
            bookingId={bookingId}
            onBookingIdChange={setBookingId}
            onPaymentComplete={handlePaymentComplete}
          />
        );

      case 1:
        return (
         <QRPass
  bookingId={bookingId}
  payment={payment}
  bookingDetails={bookingDetails}
  qrPass={qrPass}
  onQrGenerated={handleQrGenerated}
/>
        );

      case 2:
        return (
          <Entry
            qrPass={qrPass}
            onEntryComplete={handleEntryComplete}
          />
        );

      case 3:
        return (
          <Exit
            bookingId={bookingId}
            session={session}
            onExitComplete={handleExitComplete}
          />
        );

      case 4:
        return <Receipt payment={payment} session={exitData || session} />;

      default:
        return null;
    }
  };

  return (
    <div className="min-h-screen bg-[#F5F7FA] px-4 py-8 sm:px-6 lg:px-10">
      <div className="mx-auto max-w-6xl">
        <div className="mb-8 rounded-2xl border border-gray-100 bg-white px-5 py-6 shadow-sm sm:px-8">
          <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="text-xs font-bold uppercase tracking-[0.18em] text-[#087E83]">
                SmartPark Plus
              </p>
              <h2 className="mt-1 text-lg font-bold text-[#102A43]">
                Parking process
              </h2>
            </div>

            <span className="rounded-full bg-[#E8F6F5] px-4 py-2 text-xs font-semibold text-[#087E83]">
              Step {currentStep + 1} of {TOTAL_STEPS}
            </span>
          </div>

          <StepProgress currentStep={currentStep} />
        </div>

        <div className="rounded-2xl border border-gray-100 bg-white p-5 shadow-sm sm:p-8 lg:p-10">
          {renderPage()}

          {currentStep < TOTAL_STEPS - 1 ? (
            <StepNavigation
              currentStep={currentStep}
              totalSteps={TOTAL_STEPS}
              onBack={handleBack}
              onNext={handleNext}
              nextDisabled={!canContinue}
              nextLabel={
                currentStep === 0
                  ? "Continue to QR Pass"
                  : currentStep === 1
                  ? "Continue to Entry"
                  : currentStep === 2
                  ? "Continue to Exit"
                  : "View Receipt"
              }
            />
          ) : (
            <div className="mt-8 flex flex-wrap items-center justify-between gap-4 border-t border-gray-100 pt-6">
              <button
                type="button"
                onClick={handleBack}
                className="rounded-xl px-5 py-3 text-sm font-semibold text-gray-600 hover:bg-gray-100"
              >
                Back
              </button>

              <button
                type="button"
                onClick={handleFinish}
                className="inline-flex items-center gap-2 rounded-xl bg-[#087E83] px-6 py-3 text-sm font-semibold text-white hover:bg-[#06696D]"
              >
                <RotateCcw size={17} />
                Start again
              </button>
            </div>
          )}
        </div>

        <div className="mt-6 flex items-center justify-center gap-2 text-center text-xs text-gray-400">
          <CheckCircle2 size={14} />
          SmartPark Plus · Parking Management System
        </div>
      </div>
    </div>
  );
}

export default App;