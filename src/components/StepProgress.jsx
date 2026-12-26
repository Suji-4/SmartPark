import { Check } from "lucide-react";

const steps = ["Payment", "QR Pass", "Entry", "Exit", "Receipt"];

export default function StepProgress({ currentStep }) {
  return (
    <div className="w-full">
      <div className="flex items-center justify-between">
        {steps.map((step, index) => {
          const completed = index < currentStep;
          const active = index === currentStep;

          return (
            <div key={step} className="flex flex-1 items-center last:flex-none">
              <div className="flex flex-col items-center">
                <div
                  className={`flex h-9 w-9 items-center justify-center rounded-full border-2 text-sm font-semibold transition ${
                    completed
                      ? "border-[#087E83] bg-[#087E83] text-white"
                      : active
                      ? "border-[#087E83] bg-white text-[#087E83]"
                      : "border-gray-200 bg-white text-gray-400"
                  }`}
                >
                  {completed ? <Check size={17} /> : index + 1}
                </div>

                <span
                  className={`mt-2 hidden text-xs font-medium sm:block ${
                    active || completed ? "text-[#102A43]" : "text-gray-400"
                  }`}
                >
                  {step}
                </span>
              </div>

              {index !== steps.length - 1 && (
                <div
                  className={`mx-2 mb-5 h-[2px] flex-1 sm:mb-5 ${
                    completed ? "bg-[#087E83]" : "bg-gray-200"
                  }`}
                />
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}