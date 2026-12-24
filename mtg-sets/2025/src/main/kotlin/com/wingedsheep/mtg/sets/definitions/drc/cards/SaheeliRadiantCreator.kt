package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SaheeliRadiantCreator = card("Saheeli, Radiant Creator") {
    manaCost = "{1}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Human Artificer"
    power = 4
    toughness = 4
    oracleText = "Whenever you cast an Artificer or artifact spell, you get {E} (an energy counter).\n" +
        "At the beginning of combat on your turn, you may pay {E}{E}{E}. When you do, create a token " +
        "that's a copy of target permanent you control, except it's a 5/5 artifact creature in addition to " +
        "its other types and has haste. Sacrifice it at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact or GameObjectFilter.Any.withSubtype("Artificer"))
        effect = Effects.GetEnergy(1)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ReflexiveTrigger(action = Effects.PayExactCounters(CounterType.ENERGY, 3)) {
            val permanent = target(TargetFilter.PermanentYouControl)
            effect = Effects.CreateTokenCopyOfTarget(
                permanent,
                overridePower = 5,
                overrideToughness = 5,
                addCardTypes = setOf("ARTIFACT", "CREATURE"),
                addedKeywords = setOf(Keyword.HASTE),
                sacrificeAtStep = Step.END,
            )
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Ernanda Souza"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fea0781-e933-47ef-9414-92c8652a7778.jpg?1783907753"
        ruling("2025-02-07", "Any abilities of the copied permanent that trigger when that permanent enters will trigger. Any “as [this permanent] enters” or “[this permanent] enters with” abilities of the chosen permanent will also work.")
        ruling("2025-02-07", "Energy counters aren’t mana. They don’t go away as steps, phases, and turns end, and effects that add mana “of any type” can’t give you energy counters.")
        ruling("2025-02-07", "Energy counters are a kind of counter that a player may have. They’re not associated with any specific permanents.")
        ruling("2025-02-07", "Keep track of how many energy counters each player has. Potential ways to track this include writing them down on paper or using dice, but any method that is clear and mutually agreeable is fine.")
        ruling("2025-02-07", "If an effect says you get one or more {E}, you get that many energy counters. To pay one or more {E}, you lose that many energy counters. You can’t pay more energy counters than you have. Any effects that interact with counters a player gets, has, or loses can interact with energy counters.")
        ruling("2025-02-07", "Some spells and abilities which give you {E} or say you “may pay” some amount of {E} require one or more targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won’t resolve. None of its effects will happen, you won’t get any {E} from it, and you won’t get the chance to pay any {E} for its effects even if you want to.")
        ruling("2025-02-07", "{E} is the energy symbol. It represents one energy counter.")
        ruling("2025-02-07", "The token you create copies the original characteristics of the permanent as printed on the card or, for a token, as stated by the effect that created that token (unless it’s copying something else; see below). It doesn’t copy whether that permanent is tapped or untapped, whether it has any counters on it or Auras or Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2025-02-07", "Some spells and abilities say that you “may pay” a certain amount of {E}. You can’t pay that amount multiple times to multiply the effect. You simply choose whether or not to pay that amount of {E} as the ability resolves.")
        ruling("2025-02-07", "If the copied permanent has {X} in its mana cost, X is 0.")
        ruling("2025-02-07", "If the copied permanent is copying something else, then the token enters the battlefield as whatever that permanent copied.")
        ruling("2025-02-07", "Some spells and abilities say that you “may pay” a certain amount of {E}, then describes an effect that happens “if you do.” In that case, no player may take actions to try to stop the ability’s effect after you make your choice. If the payment is instead followed by the phrase “when you do” followed by an effect, then after you choose to pay {E}, a new triggered ability called a reflexive trigger is put on the stack, and you choose targets for the reflexive trigger (if the effect asks for targets). Players may respond as normal to this new triggered ability. Once that reflexive trigger resolves, the effect will finally occur.")
    }
}
