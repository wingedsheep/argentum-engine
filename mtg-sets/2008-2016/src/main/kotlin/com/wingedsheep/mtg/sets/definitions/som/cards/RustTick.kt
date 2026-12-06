package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Rust Tick — Scars of Mirrodin #198
 * {3} · Artifact Creature — Insect · 1/3
 *
 * You may choose not to untap this creature during your untap step.
 * {1}, {T}: Tap target artifact. It doesn't untap during its controller's untap step for as long
 * as this creature remains tapped.
 *
 * The Phyrexian Gremlins lock with a {1} added to the cost: [Effects.Tap] then a
 * [AbilityFlag.DOESNT_UNTAP] grant lasting [Duration.WhileSourceTapped]. The grant is on the
 * artifact, not tied to its controller, so it follows the artifact across control changes, and
 * untapping the artifact by other means doesn't end it — only Rust Tick untapping or leaving does.
 */
val RustTick = card("Rust Tick") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = 1
    toughness = 3
    oracleText = "You may choose not to untap this creature during your untap step.\n" +
        "{1}, {T}: Tap target artifact. It doesn't untap during its controller's untap step for as long " +
        "as this creature remains tapped."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.Tap(artifact) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, artifact, Duration.WhileSourceTapped("Rust Tick"))
        description = "{1}, {T}: Tap target artifact. It doesn't untap during its controller's untap step " +
            "for as long as this creature remains tapped."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "198"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d638741-1cfe-4496-8d7e-7849a82dcb24.jpg?1783941698"
        ruling("2011-01-01", "You may target a tapped artifact with Rust Tick's activated ability.")
        ruling("2011-01-01", "If the affected artifact is untapped by some other spell or ability, Rust Tick's effect will not end. If you keep Rust Tick tapped, and that artifact becomes tapped again, Rust Tick will continue to prevent it from being untapped during its controller's untap step.")
        ruling("2011-01-01", "Rust Tick doesn't track the artifact's controller. If the affected artifact changes controllers, Rust Tick will prevent it from being untapped during its new controller's untap step.")
        ruling("2011-01-01", "If Rust Tick untaps or leaves the battlefield, its effect will end. This has no immediate visible effect on the affected artifact. (It doesn't untap immediately, for example.) The artifact will just untap as normal during its controller's next untap step.")
        ruling("2011-01-01", "If you control both Rust Tick and the affected artifact, that artifact won't untap during the untap step in which you choose to untap Rust Tick. (It will untap during your next one.)")
    }
}
