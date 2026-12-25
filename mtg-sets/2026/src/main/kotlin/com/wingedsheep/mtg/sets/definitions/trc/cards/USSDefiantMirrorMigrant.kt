package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.station
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val USSDefiantMirrorMigrant = card("U.S.S. Defiant, Mirror Migrant") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Spacecraft"
    power = 5
    toughness = 5
    oracleText = "Flash\n" +
        "When U.S.S. Defiant enters, it and up to one target creature you control phase out. (Treat them " +
        "and anything attached to them as though they don't exist until your next turn.)\n" +
        "Station\n" +
        "8+ | Flying"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl, optional = true)
        effect = Effects.PhaseOut(EffectTarget.Self) then Effects.PhaseOut(t)
    }

    station()

    staticAbility {
        ability = GrantCardType("CREATURE", GroupFilter.source())
        condition = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 8)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
        condition = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 8)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Arthur Yuan"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c347d57-4a92-42eb-b703-d4bec298e94b.jpg?1793281306"
        ruling("2026-10-07", "You don't have to choose a target for U.S.S. Defiant's enters ability, but if you do, and that target is illegal as that ability tries to resolve, the ability won't resolve and none of its effects will happen. Nothing will phase out.")
        ruling("2026-10-07", "If the tapped creature has negative power, no charge counters are put onto or removed from the permanent with station.")
        ruling("2026-10-07", "Phasing out doesn't cause permanents to leave or re-enter the battlefield, so no \"leaves the battlefield\" or \"enters\" abilities will trigger.")
        ruling("2026-10-07", "Use the tapped creature's power as the station ability resolves to determine how many charge counters to put on the permanent with station. If that creature isn't on the battlefield at that time, use its power as it last existed on the battlefield.")
        ruling("2026-10-07", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2026-10-07", "If a station card has a power and toughness box printed in one of the striations in its text box, it's not a creature unless it has the appropriate number of charge counters on it. That card also doesn't have that power and toughness in any zone other than the battlefield.")
        ruling("2026-10-07", "Permanents phase back in during their controller's untap step, immediately before that player untaps their permanents. Creatures that phase in this way are able to attack and pay a cost of {T} during that turn. If a permanent had counters on it when it phased out, it will have those counters when it phases back in.")
        ruling("2026-10-07", "Each station card has one or more striations in its text box. Each striation is preceded by a station symbol—a circle surrounding a number and a plus sign.")
        ruling("2026-10-07", "If a permanent with station becomes a creature, it will be able to attack if it's been under your control continuously since the turn began. That is, it doesn't matter how long it's been a creature, just how long it's been on the battlefield.")
        ruling("2026-10-07", "A station card is a card with the station keyword ability. The station keyword means \"Tap another untapped creature you control: Put a number of charge counters on this permanent equal to the tapped creature's power. Activate only as a sorcery.\"")
        ruling("2026-10-07", "Even if a permanent with station has equal or greater charge counters than the number in its last station symbol, you can still activate its station ability. Adding more charge counters won't give it additional abilities, but other effects or cards might make those extra counters relevant.")
        ruling("2026-10-07", "If another permanent becomes a copy of a permanent represented by a station card, all of its printed abilities, including the ones represented by station symbols, are copied. Its current characteristics and the number of charge counters on it are not copied. The abilities (and in some cases, types, power, and toughness) are determined based on the number of charge counters on the copy.")
        ruling("2026-10-07", "Spacecraft is an artifact type with no special meaning. It doesn't grant the artifact any intrinsic abilities. Other cards may care about which artifacts are Spacecraft.")
        ruling("2026-10-07", "If that station symbol is in the same striation as a power and toughness box, it instead means \"As long as this permanent has N or more charge counters on it, it has [abilities] and is a creature with base power and toughness [P/T] in addition to its other types.\"")
        ruling("2026-10-07", "Each station symbol represents an ability. A station symbol means \"As long as this permanent has N or more charge counters on it, it has [abilities],\" where N is the number inside the symbol and [abilities] are all the abilities found inside the same striation as that symbol.")
        ruling("2026-10-07", "If an effect causes a permanent with station to become a creature by some means other than having the appropriate number of charge counters on it, it won't use any power and toughness values printed in its text box. Instead, it will use whatever base power and toughness was set by the effect that made it a creature.")
        ruling("2026-10-07", "Phased-out permanents are treated as though they don't exist. They can't be the target of spells or abilities, their static abilities have no effect on the game, their triggered abilities can't trigger, they can't attack or block, and so on.")
        ruling("2026-10-07", "Any continuous effects with a \"for as long as\" duration ignore phased-out objects. If ignoring those objects causes the effect's conditions to no longer be met, the duration will expire.")
        ruling("2026-10-07", "As a permanent is phased out, Auras and Equipment attached to it also phase out at the same time. Those Auras and Equipment will phase in at the same time that permanent does, and they'll phase in still attached to that permanent.")
        ruling("2026-10-07", "An attacking or blocking creature that phases out is removed from combat.")
        ruling("2026-10-07", "The abilities of a permanent with station are based on the number of charge counters it has. This means that if a permanent with station gets charge counters due to some other effect (such as proliferate) or loses charge counters somehow, its abilities change accordingly. The same is true for determining whether that permanent is a creature.")
    }
}
