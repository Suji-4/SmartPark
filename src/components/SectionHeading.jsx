export default function SectionHeading({ eyebrow, title, description }) {
  return (
    <div className="mb-7">
      <p className="mb-2 text-xs font-bold uppercase tracking-[0.18em] text-[#087E83]">
        {eyebrow}
      </p>

      <h1 className="text-2xl font-bold tracking-tight text-[#102A43] sm:text-3xl">
        {title}
      </h1>

      <p className="mt-2 max-w-2xl text-sm leading-6 text-gray-500">
        {description}
      </p>
    </div>
  );
}