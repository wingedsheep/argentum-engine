package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RoseTyler = card("Rose Tyler") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 2
    oracleText = "Rose Tyler gets +1/+1 for each time counter on it.\n" +
        "Bad Wolf — Whenever Rose Tyler attacks, put a time counter on it for each suspended card you own " +
        "and each other permanent you control with a time counter on it.\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    staticAbility {
        ability = GrantDynamicStats(powerBonus = DynamicAmounts.countersOnSelf(CounterType.TIME), toughnessBonus = DynamicAmounts.countersOnSelf(CounterType.TIME), filter = GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val suspended = gather(Zone.EXILE, filter = GameObjectFilter.Any.suspended())
            val others = gather(GameObjectFilter.Permanent.youControl().withCounter(CounterType.TIME), excludeSelf = true)
            run(Effects.AddDynamicCounters(CounterType.TIME, suspended.count + others.count, EffectTarget.Self))
        }
    }

    keywordAbility(KeywordAbility.doctorsCompanion())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Luisa J. Preissler"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3aa8d034-f98c-4e27-b6af-850eadf59941.jpg?1783914686"
        ruling("2023-10-13", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2023-10-13", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined.")
        ruling("2023-10-13", "A suspended card is a card in exile with suspend that has at least one time counter on it. That includes any cards which were put there by an effect that says they \"gain suspend\" or similar.")
        ruling("2023-10-13", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2023-10-13", "The Doctor's companion ability allows you to have two commanders if one has the ability and the other is a legendary creature that is a Time Lord Doctor and has no other creature types. Creatures with the changeling ability, for example, can't be a second commander this way.")
        ruling("2023-10-13", "Although Doctor's companion is a new variant of the partner ability, the rules for partner have not otherwise changed. Notably, Time Lord Doctors and cards with Doctor's companion do not interact with cards which have another partner ability.")
        ruling("2023-10-13", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2023-10-13", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
    }
}
