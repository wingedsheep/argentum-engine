package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SilverquillLecturer = card("Silverquill Lecturer") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Wizard"
    power = 3
    toughness = 3
    oracleText = "Creature spells you cast have demonstrate. (Whenever you cast a creature spell, you may copy it. " +
        "If you do, choose an opponent to also copy it. Each copy becomes a token.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature)
        effect = Effects.May(
            Effects.CopyTargetSpell(EffectTarget.TriggeringEntity) then
                Effects.ChooseOpponent("Choose an opponent to copy the creature spell") then
                Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copier = Player.ChosenOpponent),
            prompt = "Copy the creature spell and let an opponent copy it too?",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Ryan Pancoast"
        flavorText = "\"Did you bring enough to share with the rest of the class?\""
        imageUri = "https://cards.scryfall.io/normal/front/5/3/5360b208-76c0-4757-a78f-723662b3353f.jpg?1783911425"
        ruling("2024-06-07", "Resolving copies of permanent spells become tokens as they enter the battlefield. These tokens are not considered \"created\" when this happens.")
        ruling("2024-06-07", "If you cast a spell with demonstrate and both you and an opponent copy it, the opponent's copy will resolve first, then your copy will resolve, and finally the original spell will resolve.")
        ruling("2024-06-07", "You choose whether to make a copy as the demonstrate ability resolves. This happens before the original spell resolves. Your copy goes on the stack above the original spell.")
        ruling("2024-06-07", "If you cast the spell and choose not to copy it, no opponent will get to copy it either.")
        ruling("2024-06-07", "If you copy a spell with demonstrate, you then immediately choose an opponent. If they copy the spell, it goes on top of the stack.")
        ruling("2024-06-07", "If any additional or alternative costs were paid to cast the spell with demonstrate, the copies will see those choices as well. For example, if the spell has a kicker ability and was kicked, the copies will also be kicked")
        ruling("2024-06-07", "If the spell had an X value chosen for it as it was cast, the copies will have the same value of X.")
    }
}
