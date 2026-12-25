package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AceFearlessRebel = card("Ace, Fearless Rebel") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Rebel"
    power = 2
    toughness = 2
    oracleText = "Nitro-9 — Whenever Ace attacks, you may sacrifice an artifact. When you do, put a +1/+1 counter " +
        "on Ace, then it fights up to one target creature defending player controls.\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeOwn(GameObjectFilter.Artifact),
            optional = true,
        ) {
            val t = target(TargetFilter.Creature.defendingPlayerControls(), optional = true)
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.Fight(EffectTarget.Self, t)
        }
    }

    keywordAbility(KeywordAbility.doctorsCompanion())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Colin Boyer"
        flavorText = "\"Wicked!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75f001a0-8393-4977-84bb-cde39740606c.jpg?1783914645"
        ruling("2023-10-13", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2023-10-13", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2023-10-13", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined.")
        ruling("2023-10-13", "If you choose no target for Ace's Nitro-9 ability, you will put a +1/+1 counter on it. However, if you choose a target and it is an illegal target as the ability tries to resolve, you won't put a +1/+1 counter on Ace. In either case, no fight will happen and no creature will deal or be dealt damage.")
        ruling("2023-10-13", "The Doctor's companion ability allows you to have two commanders if one has the ability and the other is a legendary creature that is a Time Lord Doctor and has no other creature types. Creatures with the changeling ability, for example, can't be a second commander this way.")
        ruling("2023-10-13", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2023-10-13", "Although Doctor's companion is a new variant of the partner ability, the rules for partner have not otherwise changed. Notably, Time Lord Doctors and cards with Doctor's companion do not interact with cards which have another partner ability.")
        ruling("2023-10-13", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
    }
}
