package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.station
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val USSStargazerHereAndThere = card("U.S.S. Stargazer, Here and There") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Spacecraft"
    power = 4
    toughness = 3
    oracleText = "Station (Tap another creature you control: Put charge counters equal to its power on this " +
        "Spacecraft. Station only as a sorcery. It's an artifact creature at 6+.)\n" +
        "6+ | Flying\n" +
        "Picard Maneuver — Whenever U.S.S. Stargazer attacks, create a tapped and attacking 4/3 colorless " +
        "Spacecraft Illusion artifact creature token with flying. Exile that token at end of combat."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        triggerRestriction = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 6)
        effect = Effects.CreateToken(
            power = 4, toughness = 3, count = 1,
            creatureTypes = setOf("Spacecraft", "Illusion"),
            keywords = setOf(Keyword.FLYING),
            artifactToken = true, tapped = true, attacking = true,
            attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES, exileAtStep = Step.END_COMBAT,
            imageUri = "https://cards.scryfall.io/normal/front/4/9/4990678f-162e-407d-8ab2-5ecf38de280a.jpg?1793363594"
        )
    }

    station()

    staticAbility {
        ability = GrantCardType("CREATURE", GroupFilter.source())
        condition = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 6)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
        condition = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 6)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Alexander Forssberg"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b63286ae-127b-4eb0-870f-f105decf575a.jpg?1793111838"
        ruling("2026-10-07", "If that station symbol is in the same striation as a power and toughness box, it instead means \"As long as this permanent has N or more charge counters on it, it has [abilities] and is a creature with base power and toughness [P/T] in addition to its other types.\"")
        ruling("2026-10-07", "If another permanent becomes a copy of a permanent represented by a station card, all of its printed abilities, including the ones represented by station symbols, are copied. Its current characteristics and the number of charge counters on it are not copied. The abilities (and in some cases, types, power, and toughness) are determined based on the number of charge counters on the copy.")
        ruling("2026-10-07", "Use the tapped creature's power as the station ability resolves to determine how many charge counters to put on the permanent with station. If that creature isn't on the battlefield at that time, use its power as it last existed on the battlefield.")
        ruling("2026-10-07", "A station card is a card with the station keyword ability. The station keyword means \"Tap another untapped creature you control: Put a number of charge counters on this permanent equal to the tapped creature's power. Activate only as a sorcery.\"")
        ruling("2026-10-07", "Each station symbol represents an ability. A station symbol means \"As long as this permanent has N or more charge counters on it, it has [abilities],\" where N is the number inside the symbol and [abilities] are all the abilities found inside the same striation as that symbol.")
        ruling("2026-10-07", "Even if a permanent with station has equal or greater charge counters than the number in its last station symbol, you can still activate its station ability. Adding more charge counters won't give it additional abilities, but other effects or cards might make those extra counters relevant.")
        ruling("2026-10-07", "If an effect causes a permanent with station to become a creature by some means other than having the appropriate number of charge counters on it, it won't use any power and toughness values printed in its text box. Instead, it will use whatever base power and toughness was set by the effect that made it a creature.")
        ruling("2026-10-07", "If the tapped creature has negative power, no charge counters are put onto or removed from the permanent with station.")
        ruling("2026-10-07", "If a permanent with station becomes a creature, it will be able to attack if it's been under your control continuously since the turn began. That is, it doesn't matter how long it's been a creature, just how long it's been on the battlefield.")
        ruling("2026-10-07", "Each station card has one or more striations in its text box. Each striation is preceded by a station symbol—a circle surrounding a number and a plus sign.")
        ruling("2026-10-07", "The abilities of a permanent with station are based on the number of charge counters it has. This means that if a permanent with station gets charge counters due to some other effect (such as proliferate) or loses charge counters somehow, its abilities change accordingly. The same is true for determining whether that permanent is a creature.")
        ruling("2026-10-07", "Spacecraft is an artifact type with no special meaning. It doesn't grant the artifact any intrinsic abilities. Other cards may care about which artifacts are Spacecraft.")
        ruling("2026-10-07", "If a station card has a power and toughness box printed in one of the striations in its text box, it's not a creature unless it has the appropriate number of charge counters on it. That card also doesn't have that power and toughness in any zone other than the battlefield.")
    }
}
