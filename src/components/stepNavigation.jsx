import { ArrowLeft, ArrowRight } from "lucide-react";

export default function StepNavigation({
  onBack,
  onNext,
  currentStep,
  totalSteps,
  nextLabel = "Continue",
  nextDisabled = false,
}) {
  return (
    <div className="mt-8 flex items-center justify-between border-t border-gray-100 pt-6">
      <button
        type="button"
        onClick={onBack}
        disabled={currentStep === 0}
        className="inline-flex items-center gap-2 rounded-xl px-5 py-3 text-sm font-semibold text-gray-600 hover:bg-gray-100 disabled:cursor-not-allowed disabled:text-gray-300"
      >
        <ArrowLeft size={17} />
        Back
      </button>

      {currentStep < totalSteps - 1 && (
        <button
          type="button"
          onClick={onNext}
          disabled={nextDisabled}
          className="inline-flex items-center gap-2 rounded-xl bg-[#102A43] px-6 py-3 text-sm font-semibold text-white hover:bg-[#087E83] disabled:cursor-not-allowed disabled:opacity-40"
        >
          {nextLabel}
          <ArrowRight size={17} />
        </button>
      )}
    </div>
  );
}