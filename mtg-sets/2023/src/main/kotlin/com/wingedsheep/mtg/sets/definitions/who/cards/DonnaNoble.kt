package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.dsl.Targets

val DonnaNoble = card("Donna Noble") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 4
    oracleText = "Soulbond (You may pair this creature with another unpaired creature when either enters. They " +
        "remain paired for as long as you control both of them.)\n" +
        "Whenever Donna Noble or a creature it's paired with is dealt damage, Donna Noble deals that much " +
        "damage to target opponent.\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    keywords(Keyword.SOULBOND)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.sourceItself() or GameObjectFilter.Creature.pairedWith(GameObjectFilter.Creature.sourceItself())).isDealtDamage()
        val t = target(Targets.Opponent)
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), t)
    }

    keywordAbility(KeywordAbility.doctorsCompanion())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6ffec6a-fbba-46cc-becb-4ee5ef8c4971.jpg?1783914654"
        ruling("2023-10-13", "The Doctor's companion ability allows you to have two commanders if one has the ability and the other is a legendary creature that is a Time Lord Doctor and has no other creature types. Creatures with the changeling ability, for example, can't be a second commander this way.")
        ruling("2023-10-13", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2023-10-13", "If Donna is paired with another creature and they are both dealt damage at the same time, the second ability triggers twice.")
        ruling("2023-10-13", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2023-10-13", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined.")
        ruling("2023-10-13", "Although Doctor's companion is a new variant of the partner ability, the rules for partner have not otherwise changed. Notably, Time Lord Doctors and cards with Doctor's companion do not interact with cards which have another partner ability.")
        ruling("2023-10-13", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2023-10-13", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2023-10-13", "Donna's ability triggers when either creature is dealt damage even if one or both were dealt lethal damage.")
    }
}
