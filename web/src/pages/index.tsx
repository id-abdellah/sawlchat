import { authStoreLogout } from "@/store/auth.store";

export default function MainPage() {
	const logoutHandler: () => void = () => {
		authStoreLogout();
		location.reload();
	};

	return (
		<div>
			Main App Entry <br /> <button onClick={logoutHandler}>log out</button>
		</div>
	);
}
