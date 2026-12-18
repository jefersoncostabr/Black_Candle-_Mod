package net.mcreator.whitherskull;

public final class JumpGesture {
	private static final int MAX_GAP_TICKS = 10;
	private final int requiredPresses;
	private final int requiredHoldTicks;
	private int ticks;
	private int lastPressTick = -MAX_GAP_TICKS - 1;
	private int presses;
	private int heldTicks;
	private boolean wasDown;
	private boolean activated;

	public JumpGesture(int requiredPresses, int requiredHoldTicks) {
		this.requiredPresses = requiredPresses;
		this.requiredHoldTicks = requiredHoldTicks;
	}

	public enum Action {
		NONE, ACTIVATE, RELEASE
	}

	public Action update(boolean down) {
		ticks++;
		Action action = Action.NONE;
		if (down && !wasDown) {
			presses = ticks - lastPressTick <= MAX_GAP_TICKS ? presses + 1 : 1;
			lastPressTick = ticks;
			heldTicks = 0;
		}
		if (down && wasDown && presses >= requiredPresses && !activated && ++heldTicks >= requiredHoldTicks) {
			activated = true;
			action = Action.ACTIVATE;
		}
		if (!down && wasDown) {
			if (activated) {
				action = Action.RELEASE;
				activated = false;
				presses = 0;
			} else if (presses >= requiredPresses) {
				presses = 0;
			}
		}
		wasDown = down;
		return action;
	}

	public void reset() {
		ticks = 0;
		lastPressTick = -MAX_GAP_TICKS - 1;
		presses = 0;
		heldTicks = 0;
		wasDown = false;
		activated = false;
	}

	public int presses() {
		return presses;
	}

	public int heldTicks() {
		return heldTicks;
	}

	public boolean activated() {
		return activated;
	}

	public int ticksUntilGestureExpires() {
		return Math.max(0, MAX_GAP_TICKS - (ticks - lastPressTick));
	}

	public int requiredPresses() {
		return requiredPresses;
	}

	public int requiredHoldTicks() {
		return requiredHoldTicks;
	}
}
