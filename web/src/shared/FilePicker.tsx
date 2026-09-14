import type React from "react"
import { Input } from "./components/ui/input"
import { useRef } from "react"

type FilePickerProps = {
	accept?: string,
	multiple?: boolean,
	disabled?: boolean
	onFilesSelected: (files: File[]) => void,
	children: React.ReactNode
}

export default function FilePicker({ accept, multiple, disabled, onFilesSelected, children }: FilePickerProps) {

	const inputRef = useRef<HTMLInputElement>(null);

	function handleChange(e: React.ChangeEvent<HTMLInputElement>) {
		const files = Array.from(e.target.files ?? []);
		onFilesSelected(files);
	}

	return (
		<>
			<div onClick={() => inputRef.current && inputRef.current.click()}>
				{children}
			</div>
			<Input
				type="file"
				hidden
				disabled={disabled}
				ref={inputRef}
				multiple={multiple}
				accept={accept}
				onChange={handleChange}
			/>
		</>
	)
}